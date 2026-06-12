package backend.academy.linktracker.scrapper.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.properties.NotificationProperties;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

@ExtendWith(MockitoExtension.class)
class KafkaLinkUpdateProducerTest {

    @Mock
    private KafkaTemplate<String, LinkUpdateRequest> kafkaTemplate;

    @Mock
    private SendResult<String, LinkUpdateRequest> sendResult;

    @Mock
    private RecordMetadata recordMetadata;

    @Test
    void shouldSendLinkUpdateToConfiguredTopicWithLinkIdKey() {
        LinkUpdateRequest request = new LinkUpdateRequest(
                42L, "https://github.com/example/repo", "repository updated", List.of(123456789L));
        NotificationProperties properties = new NotificationProperties();
        properties.getKafka().setTopic("link-updates");
        KafkaLinkUpdateProducer producer = new KafkaLinkUpdateProducer(kafkaTemplate, properties);

        when(sendResult.getRecordMetadata()).thenReturn(recordMetadata);
        when(recordMetadata.topic()).thenReturn("link-updates");
        when(recordMetadata.partition()).thenReturn(0);
        when(recordMetadata.offset()).thenReturn(1L);
        when(kafkaTemplate.send("link-updates", "42", request))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        producer.send(request);

        verify(kafkaTemplate).send("link-updates", "42", request);
    }

    @Test
    void shouldLogAndSurviveKafkaSendFailure() {
        LinkUpdateRequest request = new LinkUpdateRequest(
                42L, "https://github.com/example/repo", "repository updated", List.of(123456789L));
        NotificationProperties properties = new NotificationProperties();
        properties.getKafka().setTopic("link-updates");
        KafkaLinkUpdateProducer producer = new KafkaLinkUpdateProducer(kafkaTemplate, properties);

        when(kafkaTemplate.send("link-updates", "42", request))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("kafka down")));

        producer.send(request);

        verify(kafkaTemplate).send("link-updates", "42", request);
    }
}
