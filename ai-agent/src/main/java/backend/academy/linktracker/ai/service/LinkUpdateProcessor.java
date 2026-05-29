package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.filter.UpdateFilter;
import backend.academy.linktracker.ai.kafka.ProcessedLinkUpdatePublisher;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.ai.summarization.Summarizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateProcessor {

    private static final String DEFAULT_PRIORITY = "NORMAL";

    private final UpdateFilter updateFilter;
    private final Summarizer summarizer;
    private final ProcessedLinkUpdatePublisher publisher;
    private final AiAgentProperties properties;

    public void process(RawLinkUpdate update) {
        if (!updateFilter.accept(update)) {
            log.atInfo().addKeyValue("linkId", update.id()).log("Update filtered out");
            return;
        }

        String description = summarizeIfNeeded(update.description());

        ProcessedLinkUpdate processed =
                new ProcessedLinkUpdate(update.id(), description, update.tgChatIds(), DEFAULT_PRIORITY);

        publisher.publish(processed);
    }

    private String summarizeIfNeeded(String description) {
        if (description.length() <= properties.getSummarization().getThreshold()) {
            return description;
        }

        return summarizer.summarize(description);
    }
}
