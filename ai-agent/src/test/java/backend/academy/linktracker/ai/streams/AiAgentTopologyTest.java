package backend.academy.linktracker.ai.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.ai.filter.UpdateFilter;
import backend.academy.linktracker.ai.prioritization.PriorityClassifier;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.ai.summarization.Summarizer;
import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.api.dto.RawLinkUpdate;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

class AiAgentTopologyTest {

    private static final String AUTHOR = "Vladimir";
    private static final String URL = "https://github.com/test-owner/test-repo";
    private static final long WINDOW_CLOSE_TIMESTAMP = 40_000L;

    private AiAgentProperties properties;
    private Summarizer summarizer;
    private TopologyTestDriver driver;
    private Serde<String> stringSerde;
    private JacksonJsonSerde<RawLinkUpdate> rawSerde;
    private JacksonJsonSerde<ProcessedLinkUpdate> processedSerde;
    private TestInputTopic<String, RawLinkUpdate> inputTopic;
    private TestOutputTopic<String, ProcessedLinkUpdate> outputTopic;

    @BeforeEach
    void setUp() {
        properties = new AiAgentProperties();
        properties.getKafka().setInputTopic("link.raw-updates");
        properties.getKafka().setOutputTopic("link.processed-updates");
        properties.getFiltering().setStopWords(List.of("spam"));
        properties.getFiltering().setExcludedAuthors(List.of("bot-user"));
        properties.getFiltering().setMinLength(5);
        properties.getPrioritization().setHighKeywords(List.of("critical", "security"));
        properties.getPrioritization().setLowKeywords(List.of("typo", "docs"));
        properties.getGrouping().setWindow(Duration.ofSeconds(30));
        properties.getSummarization().setThreshold(10_000);

        summarizer = mock(Summarizer.class);
        AiAgentTopology topology = new AiAgentTopology(
                new UpdateFilter(properties), summarizer, new PriorityClassifier(properties), properties);

        StreamsBuilder streamsBuilder = new StreamsBuilder();
        topology.build(streamsBuilder);

        Properties config = new Properties();
        config.put(StreamsConfig.APPLICATION_ID_CONFIG, "test-ai-agent");
        config.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "dummy:9092");
        driver = new TopologyTestDriver(streamsBuilder.build(), config);

        stringSerde = Serdes.String();
        rawSerde = serde(RawLinkUpdate.class);
        processedSerde = serde(ProcessedLinkUpdate.class);
        inputTopic = driver.createInputTopic(
                properties.getKafka().getInputTopic(), stringSerde.serializer(), rawSerde.serializer());
        outputTopic = driver.createOutputTopic(
                properties.getKafka().getOutputTopic(), stringSerde.deserializer(), processedSerde.deserializer());
    }

    @AfterEach
    void tearDown() {
        driver.close();
        stringSerde.close();
        rawSerde.close();
        processedSerde.close();
    }

    @Test
    void shouldAssignHighPriorityWhenHighKeywordPresent() {
        inputTopic.pipeInput("111", rawUpdate(1L, "Найден critical security баг", List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals(Priority.HIGH, records.getFirst().value.getPriority());
    }

    @Test
    void shouldAssignMediumPriorityWhenNoKeywords() {
        inputTopic.pipeInput("111", rawUpdate(1L, "Обновлена страница профиля пользователя", List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals(Priority.MEDIUM, records.getFirst().value.getPriority());
    }

    @Test
    void shouldAssignLowPriorityWhenLowKeywordPresent() {
        inputTopic.pipeInput("111", rawUpdate(1L, "Исправлена typo в документации", List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals(Priority.LOW, records.getFirst().value.getPriority());
    }

    @Test
    void shouldGroupMultipleUpdatesForSameChat() {
        inputTopic.pipeInput("111", rawUpdate(1L, "critical сбой на проде", List.of(111L)), 0L);
        inputTopic.pipeInput("111", rawUpdate(2L, "поправлен typo в docs", List.of(111L)), 1_000L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        ProcessedLinkUpdate group = records.getFirst().value;
        assertEquals(List.of(111L), group.getTgChatIds());
        assertEquals(Priority.HIGH, group.getPriority());
        assertTrue(group.getDescription().contains("1. critical сбой на проде"));
        assertTrue(group.getDescription().contains("2. поправлен typo в docs"));
    }

    @Test
    void shouldPassSingleUpdateWithoutGrouping() {
        inputTopic.pipeInput("222", rawUpdate(5L, "Обычная запись в журнале изменений", List.of(222L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        ProcessedLinkUpdate single = records.getFirst().value;
        assertEquals("Обычная запись в журнале изменений", single.getDescription());
        assertEquals(Priority.MEDIUM, single.getPriority());
    }

    @Test
    void shouldFanOutSingleUpdateToEachChat() {
        inputTopic.pipeInput("k", rawUpdate(7L, "Обновление для нескольких чатов", List.of(111L, 222L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(2, records.size());
    }

    @Test
    void shouldSummarizeDescriptionLongerThanThreshold() {
        properties.getSummarization().setThreshold(10);
        when(summarizer.summarize(anyString())).thenReturn("краткое резюме обновления");
        String longText = "очень длинное обновление которое нужно сократить потому что превышает порог суммаризации";

        inputTopic.pipeInput("111", rawUpdate(1L, longText, List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals("краткое резюме обновления", records.getFirst().value.getDescription());
    }

    @Test
    void shouldSummarizeOnlyPreviewBodyKeepingHeaderAndLink() {
        properties.getSummarization().setThreshold(10);
        when(summarizer.summarize("очень длинное тело новости которое нужно сократить"))
                .thenReturn("краткая суть");
        String description = "ТУСУР: новая публикация\nЗаголовок: С Днём России!\nСсылка: https://tusur.ru/x\n"
                + "Превью: очень длинное тело новости которое нужно сократить";

        inputTopic.pipeInput("111", rawUpdate(1L, description, List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals(
                "ТУСУР: новая публикация\nЗаголовок: С Днём России!\nСсылка: https://tusur.ru/x\n"
                        + "Превью: краткая суть",
                records.getFirst().value.getDescription());
    }

    @Test
    void shouldFallBackToOriginalDescriptionWhenSummarizationFails() {
        properties.getSummarization().setThreshold(10);
        when(summarizer.summarize(anyString()))
                .thenThrow(new backend.academy.linktracker.ai.summarization.SummarizationException(
                        "Ошибка при вызове summarization API", new RuntimeException("timeout")));
        String longText = "очень длинное обновление которое не удалось сократить из-за сбоя внешнего api";

        inputTopic.pipeInput("111", rawUpdate(1L, longText, List.of(111L)), 0L);
        advanceStreamTime();

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals(longText, records.getFirst().value.getDescription());
    }

    @Test
    void shouldCloseWindowsWithHeartbeatWithoutPublishingIt() {
        inputTopic.pipeInput("111", rawUpdate(1L, "Обычное обновление страницы профиля", List.of(111L)), 0L);
        inputTopic.pipeInput(
                "system:heartbeat",
                new RawLinkUpdate(0L, "system:heartbeat", "тик", List.of(0L)),
                WINDOW_CLOSE_TIMESTAMP);

        List<KeyValue<String, ProcessedLinkUpdate>> records = outputTopic.readKeyValuesToList();

        assertEquals(1, records.size());
        assertEquals("111", records.getFirst().key);
    }

    @Test
    void shouldNotPublishFilteredUpdate() {
        inputTopic.pipeInput("111", rawUpdate(1L, "spam рекламное предложение здесь", List.of(111L)), 0L);
        advanceStreamTime();

        assertTrue(outputTopic.isEmpty());
    }

    private void advanceStreamTime() {
        inputTopic.pipeInput(
                "999",
                rawUpdate(0L, "Служебное обновление для продвижения времени", List.of(999L)),
                WINDOW_CLOSE_TIMESTAMP);
    }

    private static RawLinkUpdate rawUpdate(long id, String description, List<Long> tgChatIds) {
        return new RawLinkUpdate(id, URL, description, tgChatIds).author(AUTHOR);
    }

    private static <T> JacksonJsonSerde<T> serde(Class<T> type) {
        JacksonJsonSerde<T> serde = new JacksonJsonSerde<>(type);
        serde.ignoreTypeHeaders();
        return serde;
    }
}
