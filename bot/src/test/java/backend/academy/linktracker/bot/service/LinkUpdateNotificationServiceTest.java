package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_PROCESSED_TEMPLATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.api.dto.UpdateRecipient;
import backend.academy.linktracker.bot.channel.NotificationChannel;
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
    private NotificationChannel telegramChannel;

    @Mock
    private NotificationChannel maxChannel;

    private LinkUpdateNotificationService service;

    @BeforeEach
    void setUp() {
        lenient().when(telegramChannel.enabled()).thenReturn(true);
        lenient().when(telegramChannel.name()).thenReturn("telegram");
        lenient().when(maxChannel.enabled()).thenReturn(true);
        lenient().when(maxChannel.name()).thenReturn("max");
        service = new LinkUpdateNotificationService(List.of(telegramChannel, maxChannel), new SimpleMeterRegistry());
    }

    @Test
    void shouldSkipEmptyUpdate() {
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(1L, URL, "updated", null, Priority.MEDIUM);

        service.notifyChats(update);

        verify(telegramChannel, never()).sendMessage(anyLong(), anyString());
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
        verify(telegramChannel, times(2)).sendMessage(chatIdCaptor.capture(), messageCaptor.capture());
        assertEquals(
                List.of(new SentTelegramMessage(10L, expectedMessage), new SentTelegramMessage(20L, expectedMessage)),
                IntStream.range(0, chatIdCaptor.getAllValues().size())
                        .mapToObj(index -> new SentTelegramMessage(
                                chatIdCaptor.getAllValues().get(index),
                                messageCaptor.getAllValues().get(index)))
                        .toList());
    }

    @Test
    void shouldRouteNotificationOnlyToRecipientChannel() {
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(1L, URL, "updated", List.of(10L), Priority.MEDIUM)
                .recipients(List.of(new UpdateRecipient(ChatChannel.MAX, 10L)));
        String expectedMessage = LINK_UPDATE_PROCESSED_TEMPLATE.formatted(Priority.MEDIUM, URL, "updated");

        service.notifyChats(update);

        verify(maxChannel).sendMessage(10L, expectedMessage);
        verify(telegramChannel, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void shouldSendLegacyLinkUpdateRequestToAllEnabledChannels() {
        LinkUpdateRequest request = new LinkUpdateRequest(1L, URL, "updated", List.of(10L));

        service.notifyChats(request);

        verify(telegramChannel).sendMessage(eq(10L), anyString());
        verify(maxChannel).sendMessage(eq(10L), anyString());
    }

    @Test
    void shouldSkipEmptyLegacyLinkUpdateRequest() {
        service.notifyChats(new LinkUpdateRequest(1L, URL, "updated", List.of()));

        verify(telegramChannel, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void shouldSurviveChannelFailureForRecipient() {
        doThrow(new RuntimeException("MAX недоступен")).when(maxChannel).sendMessage(anyLong(), anyString());
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(1L, URL, "updated", List.of(10L), Priority.MEDIUM)
                .recipients(List.of(
                        new UpdateRecipient(ChatChannel.MAX, 10L), new UpdateRecipient(ChatChannel.TELEGRAM, 20L)));

        service.notifyChats(update);

        verify(telegramChannel).sendMessage(eq(20L), anyString());
    }

    @Test
    void shouldSkipRecipientWhenChannelDisabled() {
        lenient().when(maxChannel.enabled()).thenReturn(false);
        ProcessedLinkUpdate update = new ProcessedLinkUpdate(1L, URL, "updated", List.of(10L), Priority.MEDIUM)
                .recipients(List.of(new UpdateRecipient(ChatChannel.MAX, 10L)));

        service.notifyChats(update);

        verify(maxChannel, never()).sendMessage(anyLong(), anyString());
        verify(telegramChannel, never()).sendMessage(anyLong(), anyString());
    }
}
