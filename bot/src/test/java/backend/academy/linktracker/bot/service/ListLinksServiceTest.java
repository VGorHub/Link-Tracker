package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.EMPTY_LIST_RESPONSE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListLinksServiceTest {

    @Mock
    private ScrapperClient scrapperClient;

    @InjectMocks
    private ListLinksService service;

    @Test
    void shouldFormatTrackedLinksList() {
        long chatId = 123L;
        when(scrapperClient.getLinks(chatId, null))
                .thenReturn(new ListLinksResponse(
                        List.of(
                                new LinkResponse(1L, "https://github.com/test-owner/test-repo")
                                        .tags(List.of("java", "sdk")),
                                new LinkResponse(2L, "https://stackoverflow.com/questions/1").tags(List.of())),
                        2));

        SendMessage result = service.getTrackedLinks(chatId);

        assertEquals(chatId, result.getChatId());
        assertTrue(result.getText().startsWith("Отслеживаемые ссылки:"));
        assertTrue(result.getText().contains("https://github.com/test-owner/test-repo"));
        assertTrue(result.getText().contains("[теги: java, sdk]"));
        assertTrue(result.getText().contains("https://stackoverflow.com/questions/1"));
    }

    @Test
    void shouldReturnEmptyMessageWhenNoTrackedLinks() {
        when(scrapperClient.getLinks(123L, null)).thenReturn(new ListLinksResponse(List.of(), 0));

        SendMessage result = service.getTrackedLinks(123L);

        assertEquals(EMPTY_LIST_RESPONSE, result.getText());
    }

    @Test
    void shouldFilterTrackedLinksByTag() {
        long chatId = 123L;
        when(scrapperClient.getLinks(chatId, "java"))
                .thenReturn(new ListLinksResponse(
                        List.of(new LinkResponse(1L, "https://github.com/test-owner/test-repo")
                                .tags(List.of("java", "sdk"))),
                        1));

        SendMessage result = service.getTrackedLinks(chatId, "java");

        assertTrue(result.getText().contains("https://github.com/test-owner/test-repo"));
        assertTrue(result.getText().contains("[теги: java, sdk]"));
    }

    @Test
    void shouldReturnEmptyMessageWhenNoLinksMatchTag() {
        long chatId = 123L;
        when(scrapperClient.getLinks(chatId, "sdk")).thenReturn(new ListLinksResponse(List.of(), 0));

        SendMessage result = service.getTrackedLinks(chatId, "sdk");

        assertEquals(EMPTY_LIST_RESPONSE, result.getText());
    }

    @Test
    void shouldReturnRegistrationMessageWhenChatNotFound() {
        when(scrapperClient.getLinks(123L, null)).thenThrow(new ScrapperClientException(404, "not found"));

        SendMessage result = service.getTrackedLinks(123L);

        assertTrue(result.getText().contains("Чат не зарегистрирован"));
        assertTrue(result.getText().contains("/start"));
    }
}
