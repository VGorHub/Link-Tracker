package backend.academy.linktracker.bot.kafka;

import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.bot.service.LinkUpdateNotificationService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateKafkaConsumerTest {

    @Mock
    private LinkUpdateNotificationService linkUpdateNotificationService;

    @InjectMocks
    private LinkUpdateKafkaConsumer consumer;

    @Test
    void shouldPassKafkaMessageToNotificationService() {
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(
                42L, "https://github.com/example/repo", "repository updated", List.of(123456789L), Priority.HIGH);

        consumer.handleUpdate(update);

        verify(linkUpdateNotificationService).notifyChats(update);
    }
}
