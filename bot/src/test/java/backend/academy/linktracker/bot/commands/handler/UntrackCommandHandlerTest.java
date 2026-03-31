package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.UntrackService;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UntrackCommandHandlerTest {

    @Mock
    private UntrackService untrackService;

    @Test
    void shouldDelegateToUntrackService() {
        when(untrackService.startUntracking(1L)).thenReturn(new SendMessage(1L, "untrack"));
        UntrackCommandHandler handler = new UntrackCommandHandler(untrackService);

        SendMessage result = handler.handle(messageUpdate(1L, "/untrack"));

        assertEquals("untrack", result.getText());
        verify(untrackService).startUntracking(1L);
    }
}
