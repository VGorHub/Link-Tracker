package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.ai.filter.UpdateFilter;
import backend.academy.linktracker.ai.prioritization.PriorityClassifier;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.ai.summarization.Summarizer;
import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.api.dto.RawLinkUpdate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.Suppressed;
import org.apache.kafka.streams.kstream.Suppressed.BufferConfig;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AiAgentTopology {

    private final UpdateFilter updateFilter;
    private final Summarizer summarizer;
    private final PriorityClassifier priorityClassifier;
    private final AiAgentProperties properties;

    @Autowired
    void registerPipeline(StreamsBuilder streamsBuilder) {
        build(streamsBuilder);
    }

    public void build(StreamsBuilder streamsBuilder) {
        streamsBuilder.stream(
                        properties.getKafka().getInputTopic(),
                        Consumed.with(Serdes.String(), jsonSerde(RawLinkUpdate.class)))
                .filter((key, value) -> value != null && updateFilter.accept(value))
                .mapValues(this::classify)
                .flatMap((key, value) -> explodePerChat(value))
                .groupByKey(Grouped.with(Serdes.Long(), jsonSerde(ChatUpdate.class)))
                .windowedBy(
                        TimeWindows.ofSizeWithNoGrace(properties.getGrouping().getWindow()))
                .aggregate(
                        UpdateGroup::empty,
                        (chatId, value, aggregate) -> aggregate.add(value),
                        Materialized.with(Serdes.Long(), jsonSerde(UpdateGroup.class)))
                .suppress(Suppressed.untilWindowCloses(BufferConfig.unbounded()))
                .toStream()
                .map((windowedKey, group) ->
                        KeyValue.pair(String.valueOf(windowedKey.key()), toProcessed(windowedKey.key(), group)))
                .to(
                        properties.getKafka().getOutputTopic(),
                        Produced.with(Serdes.String(), jsonSerde(ProcessedLinkUpdate.class)));
    }

    private ClassifiedUpdate classify(RawLinkUpdate update) {
        Priority priority = priorityClassifier.classify(update.getDescription());
        String description = summarizeIfNeeded(update.getDescription());
        return new ClassifiedUpdate(update.getId(), update.getUrl(), description, update.getTgChatIds(), priority);
    }

    private String summarizeIfNeeded(String description) {
        if (description.length() <= properties.getSummarization().getThreshold()) {
            return description;
        }
        return summarizer.summarize(description);
    }

    private List<KeyValue<Long, ChatUpdate>> explodePerChat(ClassifiedUpdate update) {
        ChatUpdate chatUpdate = new ChatUpdate(update.id(), update.url(), update.description(), update.priority());
        return update.tgChatIds().stream()
                .map(chatId -> KeyValue.pair(chatId, chatUpdate))
                .toList();
    }

    private ProcessedLinkUpdate toProcessed(Long chatId, UpdateGroup group) {
        String description = group.size() == 1 ? group.descriptions().getFirst() : numberedList(group.descriptions());
        return new ProcessedLinkUpdate(
                group.firstId(), group.firstUrl(), description, List.of(chatId), group.priority());
    }

    private String numberedList(List<String> descriptions) {
        return IntStream.range(0, descriptions.size())
                .mapToObj(index -> (index + 1) + ". " + descriptions.get(index))
                .collect(Collectors.joining("\n"));
    }

    private <T> JacksonJsonSerde<T> jsonSerde(Class<T> type) {
        JacksonJsonSerde<T> serde = new JacksonJsonSerde<>(type);
        serde.ignoreTypeHeaders();
        return serde;
    }
}
