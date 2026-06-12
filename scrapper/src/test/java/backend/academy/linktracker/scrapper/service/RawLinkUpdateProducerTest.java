package backend.academy.linktracker.scrapper.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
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
class RawLinkUpdateProducerTest {

    @Mock
    private KafkaTemplate<String, RawLinkUpdate> kafkaTemplate;

    @Mock
    private SendResult<String, RawLinkUpdate> sendResult;

    @Mock
    private RecordMetadata recordMetadata;

    @Test
    void shouldSendRawUpdateToConfiguredTopicWithLinkIdKey() {
        RawLinkUpdate update = new RawLinkUpdate(42L, "https://github.com/owner/repo", "updated", List.of(1L));
        NotificationProperties properties = new NotificationProperties();
        properties.getKafka().setRawUpdatesTopic("link.raw-updates");
        RawLinkUpdateProducer producer = new RawLinkUpdateProducer(kafkaTemplate, properties);

        when(sendResult.getRecordMetadata()).thenReturn(recordMetadata);
        when(recordMetadata.topic()).thenReturn("link.raw-updates");
        when(recordMetadata.offset()).thenReturn(1L);
        when(kafkaTemplate.send("link.raw-updates", "42", update))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        producer.send(update);

        verify(kafkaTemplate).send("link.raw-updates", "42", update);
    }

    @Test
    void shouldLogAndSurviveKafkaSendFailure() {
        RawLinkUpdate update = new RawLinkUpdate(42L, "https://github.com/owner/repo", "updated", List.of(1L));
        NotificationProperties properties = new NotificationProperties();
        properties.getKafka().setRawUpdatesTopic("link.raw-updates");
        RawLinkUpdateProducer producer = new RawLinkUpdateProducer(kafkaTemplate, properties);

        when(kafkaTemplate.send("link.raw-updates", "42", update))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("kafka down")));

        producer.send(update);

        verify(kafkaTemplate).send("link.raw-updates", "42", update);
    }
}
