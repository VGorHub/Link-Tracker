package backend.academy.linktracker.ai.streams;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "ai-agent.grouping.window=1s",
            "ai-agent.summarization.threshold=10000",
            "ai-agent.summarization.api.url=http://localhost:9999",
            "ai-agent.summarization.api.model=test-model",
            "ai-agent.summarization.api.token=test-token"
        })
@Testcontainers
class AiAgentStreamsIntegrationTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Container
    @ServiceConnection
    static ConfluentKafkaContainer kafka =
            new ConfluentKafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.8.0"));

    @DynamicPropertySource
    static void streamsProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.streams.application-id", () -> "ai-agent-it-" + UUID.randomUUID());
    }

    @Autowired
    private AiAgentProperties properties;

    private KafkaProducer<String, String> producer;
    private KafkaConsumer<String, String> consumer;

    @BeforeEach
    void setUp() {
        Map<String, Object> producerProps = new HashMap<>();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producer = new KafkaProducer<>(producerProps);

        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "it-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(List.of(properties.getKafka().getOutputTopic()));
    }

    @AfterEach
    void tearDown() {
        producer.close();
        consumer.close();
    }

    @Test
    void shouldPublishPrioritizedUpdateAndSkipFiltered() throws Exception {
        String valid = """
                {
                  "id": 100,
                  "url": "https://github.com/test-owner/test-repo",
                  "description": "Найден critical security баг в авторизации",
                  "author": "Vladimir",
                  "tgChatIds": [111]
                }
                """;
        String filtered = """
                {
                  "id": 101,
                  "url": "https://github.com/test-owner/test-repo",
                  "description": "spam рекламное предложение здесь",
                  "author": "Vladimir",
                  "tgChatIds": [111]
                }
                """;
        String tick = """
                {
                  "id": 999,
                  "url": "https://github.com/test-owner/test-repo",
                  "description": "Служебное обновление для продвижения времени",
                  "author": "Vladimir",
                  "tgChatIds": [999]
                }
                """;

        String rawTopic = properties.getKafka().getInputTopic();
        producer.send(new ProducerRecord<>(rawTopic, null, 0L, "111", valid)).get();
        producer.send(new ProducerRecord<>(rawTopic, null, 100L, "111", filtered))
                .get();
        producer.send(new ProducerRecord<>(rawTopic, null, 5_000L, "999", tick)).get();

        ProcessedLinkUpdate processed = awaitProcessed();

        assertEquals(100L, processed.getId());
        assertEquals(List.of(111L), processed.getTgChatIds());
        assertEquals(Priority.HIGH, processed.getPriority());
        assertEquals("Найден critical security баг в авторизации", processed.getDescription());
        assertFalse(processed.getDescription().contains("spam"));
    }

    private ProcessedLinkUpdate awaitProcessed() {
        List<ProcessedLinkUpdate> collected = new ArrayList<>();
        await().atMost(Duration.ofSeconds(60)).until(() -> {
            for (var consumerRecord : consumer.poll(Duration.ofMillis(500))) {
                collected.add(OBJECT_MAPPER.readValue(consumerRecord.value(), ProcessedLinkUpdate.class));
            }
            return !collected.isEmpty();
        });
        return collected.getFirst();
    }
}
