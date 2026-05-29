package backend.academy.linktracker.ai.kafka;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.ConfluentKafkaContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "ai-agent.summarization.api.token=test-token",
            "ai-agent.summarization.api.url=http://localhost:9999"
        })
@Testcontainers
class AiAgentKafkaIntegrationTest {

    private static final String RAW_TOPIC = "link.raw-updates";
    private static final String PROCESSED_TOPIC = "link.processed-updates";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Container
    @ServiceConnection
    static ConfluentKafkaContainer kafka =
            new ConfluentKafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.8.0"));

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
        consumer.subscribe(List.of(PROCESSED_TOPIC));
    }

    @AfterEach
    void tearDown() {
        producer.close();
        consumer.close();
    }

    @Test
    void shouldProcessValidUpdateAndPublishToProcessedTopic() throws Exception {
        long id = 777L;
        String payload = """
                {
                  "id": 777,
                  "description": "Репозиторий получил новый релизный тег",
                  "author": "alice",
                  "tgChatIds": [111, 222]
                }
                """;
        producer.send(new ProducerRecord<>(RAW_TOPIC, String.valueOf(id), payload))
                .get();

        ProcessedLinkUpdate processed = awaitProcessedById(id);

        assertEquals(id, processed.id());
        assertEquals("Репозиторий получил новый релизный тег", processed.description());
        assertEquals("NORMAL", processed.priority());
    }

    @Test
    void shouldSkipMalformedMessageAndKeepConsuming() throws Exception {
        producer.send(new ProducerRecord<>(RAW_TOPIC, "broken", "this is not valid json"))
                .get();

        long id = 888L;
        String payload = """
                {
                  "id": 888,
                  "description": "Другой валидный текст обновления репозитория",
                  "author": "bob",
                  "tgChatIds": [333]
                }
                """;
        producer.send(new ProducerRecord<>(RAW_TOPIC, String.valueOf(id), payload))
                .get();

        ProcessedLinkUpdate processed = awaitProcessedById(id);

        assertEquals(id, processed.id());
    }

    private ProcessedLinkUpdate awaitProcessedById(long id) {
        List<ProcessedLinkUpdate> collected = new ArrayList<>();
        await().atMost(Duration.ofSeconds(30)).until(() -> {
            for (var consumerRecord : consumer.poll(Duration.ofMillis(500))) {
                collected.add(OBJECT_MAPPER.readValue(consumerRecord.value(), ProcessedLinkUpdate.class));
            }
            return collected.stream().anyMatch(update -> update.id() == id);
        });
        return collected.stream()
                .filter(update -> update.id() == id)
                .findFirst()
                .orElseThrow();
    }
}
