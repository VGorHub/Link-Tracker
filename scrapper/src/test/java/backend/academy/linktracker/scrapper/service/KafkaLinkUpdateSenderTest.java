package backend.academy.linktracker.scrapper.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class KafkaLinkUpdateSenderTest {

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
        KafkaLinkUpdateSender sender = new KafkaLinkUpdateSender(kafkaTemplate);
        ReflectionTestUtils.setField(sender, "topic", "link-updates");

        when(sendResult.getRecordMetadata()).thenReturn(recordMetadata);
        when(recordMetadata.topic()).thenReturn("link-updates");
        when(recordMetadata.partition()).thenReturn(0);
        when(recordMetadata.offset()).thenReturn(1L);
        when(kafkaTemplate.send("link-updates", "42", request))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        sender.sendUpdate(request);

        verify(kafkaTemplate).send("link-updates", "42", request);
    }
}
