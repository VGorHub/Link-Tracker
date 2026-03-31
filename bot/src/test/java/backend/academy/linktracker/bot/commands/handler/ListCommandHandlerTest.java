package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.ListLinksService;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListCommandHandlerTest {

    @Mock
    private ListLinksService listLinksService;

    @Test
    void shouldDelegateToListLinksService() {
        when(listLinksService.getTrackedLinks(1L, null)).thenReturn(new SendMessage(1L, "list"));
        ListCommandHandler handler = new ListCommandHandler(listLinksService);

        SendMessage result = handler.handle(messageUpdate(1L, "/list"));

        assertEquals("list", result.getText());
        verify(listLinksService).getTrackedLinks(1L, null);
    }

    @Test
    void shouldDelegateToListLinksServiceWithTag() {
        when(listLinksService.getTrackedLinks(1L, "java")).thenReturn(new SendMessage(1L, "filtered"));
        ListCommandHandler handler = new ListCommandHandler(listLinksService);

        SendMessage result = handler.handle(messageUpdate(1L, "/list java"));

        assertEquals("filtered", result.getText());
        verify(listLinksService).getTrackedLinks(1L, "java");
    }
}
