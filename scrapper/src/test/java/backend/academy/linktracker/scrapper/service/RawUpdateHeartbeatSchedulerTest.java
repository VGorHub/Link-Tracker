package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.scrapper.properties.NotificationProperties;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RawUpdateHeartbeatSchedulerTest {

    @Mock
    private KafkaTemplate<String, RawLinkUpdate> kafkaTemplate;

    @Mock
    private SendResult<String, RawLinkUpdate> sendResult;

    @Test
    void shouldSendHeartbeatToRawUpdatesTopic() {
        NotificationProperties properties = new NotificationProperties();
        properties.getKafka().setRawUpdatesTopic("link.raw-updates");
        RawUpdateHeartbeatScheduler scheduler = new RawUpdateHeartbeatScheduler(kafkaTemplate, properties);

        ArgumentCaptor<RawLinkUpdate> updateCaptor = ArgumentCaptor.forClass(RawLinkUpdate.class);
        when(kafkaTemplate.send(eq("link.raw-updates"), eq("system:heartbeat"), updateCaptor.capture()))
                .thenReturn(CompletableFuture.completedFuture(sendResult));

        scheduler.sendHeartbeat();

        verify(kafkaTemplate).send(eq("link.raw-updates"), eq("system:heartbeat"), updateCaptor.capture());
        RawLinkUpdate heartbeat = updateCaptor.getValue();
        assertEquals("system:heartbeat", heartbeat.getUrl());
        assertEquals(List.of(0L), heartbeat.getTgChatIds());
    }
}
