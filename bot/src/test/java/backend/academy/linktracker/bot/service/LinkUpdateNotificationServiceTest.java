package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_TEMPLATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.bot.TelegramApiClient;
import backend.academy.linktracker.bot.support.SentTelegramMessage;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateNotificationServiceTest {

    @Mock
    private TelegramApiClient telegramApiClient;

    @InjectMocks
    private LinkUpdateNotificationService service;

    @Test
    void shouldSkipEmptyRequest() {
        LinkUpdateRequest request = new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", null);

        service.notifyChats(request);

        verify(telegramApiClient, never()).sendMessage(anyLong(), anyString());
    }

    @Test
    void shouldSendNotificationToNonNullChatsAndUseDefaultDescription() {
        LinkUpdateRequest request = new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "   ", null)
                .tgChatIds(Arrays.asList(10L, null, 20L));
        String expectedMessage = LINK_UPDATE_TEMPLATE.formatted(
                "https://github.com/test-owner/test-repo", LINK_UPDATE_DEFAULT_DESCRIPTION);

        service.notifyChats(request);

        ArgumentCaptor<Long> chatIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        verify(telegramApiClient, times(2)).sendMessage(chatIdCaptor.capture(), messageCaptor.capture());
        assertEquals(
                List.of(
                        new SentTelegramMessage(10L, expectedMessage),
                        new SentTelegramMessage(20L, expectedMessage)),
                IntStream.range(0, chatIdCaptor.getAllValues().size())
                        .mapToObj(index -> new SentTelegramMessage(
                                chatIdCaptor.getAllValues().get(index), messageCaptor.getAllValues().get(index)))
                        .toList());
    }
}
