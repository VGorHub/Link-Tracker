package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_PROCESSED_TEMPLATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.bot.TelegramApiClient;
import backend.academy.linktracker.bot.support.SentTelegramMessage;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateNotificationServiceTest {

    private static final String URL = "https://github.com/test-owner/test-repo";

    @Mock
    private TelegramApiClient telegramApiClient;

    private LinkUpdateNotificationService service;

    @BeforeEach
    void setUp() {
        service = new LinkUpdateNotificationService(telegramApiClient, new SimpleMeterRegistry());
    }

    @Test
    void shouldSkipEmptyUpdate() {
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(1L, URL, "updated", null, Priority.MEDIUM);

        service.notifyChats(update);

        verify(telegramApiClient, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void shouldSendNotificationToNonNullChatsAndUseDefaultDescription() {
        ProcessedLinkUpdate update =
                new ProcessedLinkUpdate(1L, URL, "   ", Arrays.asList(10L, null, 20L), Priority.HIGH);
        String expectedMessage =
                LINK_UPDATE_PROCESSED_TEMPLATE.formatted(Priority.HIGH, URL, LINK_UPDATE_DEFAULT_DESCRIPTION);

        service.notifyChats(update);

        ArgumentCaptor<Long> chatIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(telegramApiClient, times(2)).sendMessage(chatIdCaptor.capture(), messageCaptor.capture());
        assertEquals(
                List.of(new SentTelegramMessage(10L, expectedMessage), new SentTelegramMessage(20L, expectedMessage)),
                IntStream.range(0, chatIdCaptor.getAllValues().size())
                        .mapToObj(index -> new SentTelegramMessage(
                                chatIdCaptor.getAllValues().get(index),
                                messageCaptor.getAllValues().get(index)))
                        .toList());
    }
}
