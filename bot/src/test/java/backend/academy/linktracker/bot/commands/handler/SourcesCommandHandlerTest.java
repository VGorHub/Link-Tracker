package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.messages.BotMessages.SOURCES_UNAVAILABLE_RESPONSE;
import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkSourceInfo;
import backend.academy.linktracker.api.dto.ListSourcesResponse;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SourcesCommandHandlerTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Test
    void shouldListSupportedSources() {
        SourcesCommandHandler handler = new SourcesCommandHandler(scrapperClient);
        when(scrapperClient.getSources())
                .thenReturn(new ListSourcesResponse(List.of(
                        new LinkSourceInfo("GitHub", "отслеживание репозиториев", "https://github.com/owner/repo"),
                        new LinkSourceInfo("ТУСУР", "отслеживание страниц tusur.ru", "https://tusur.ru/ru/novosti"))));

        var result = handler.handle(messageUpdate(1L, "/sources"));

        String text = result.getText();
        assertTrue(text.contains("GitHub"));
        assertTrue(text.contains("https://github.com/owner/repo"));
        assertTrue(text.contains("ТУСУР"));
        assertTrue(text.contains("https://tusur.ru/ru/novosti"));
    }

    @Test
    void shouldReturnFallbackWhenScrapperUnavailable() {
        SourcesCommandHandler handler = new SourcesCommandHandler(scrapperClient);
        when(scrapperClient.getSources()).thenThrow(new ScrapperClientException(502, "down"));

        var result = handler.handle(messageUpdate(1L, "/sources"));

        assertEquals(SOURCES_UNAVAILABLE_RESPONSE, result.getText());
    }

    @Test
    void shouldReturnFallbackWhenSourcesEmpty() {
        SourcesCommandHandler handler = new SourcesCommandHandler(scrapperClient);
        when(scrapperClient.getSources()).thenReturn(new ListSourcesResponse(List.of()));

        var result = handler.handle(messageUpdate(1L, "/sources"));

        assertEquals(SOURCES_UNAVAILABLE_RESPONSE, result.getText());
    }
}
