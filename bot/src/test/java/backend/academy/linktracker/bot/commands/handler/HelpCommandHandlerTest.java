package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HelpCommandHandlerTest {

    @Mock
    private TelegramCommandHandler visibleB;

    @Mock
    private TelegramCommandHandler visibleA;

    @Mock
    private TelegramCommandHandler hidden;

    @Test
    void shouldRenderOnlyVisibleCommandsSortedByCommand() {
        when(visibleB.visibleInHelp()).thenReturn(true);
        when(visibleB.command()).thenReturn("/b");
        when(visibleB.description()).thenReturn("second");
        when(visibleA.visibleInHelp()).thenReturn(true);
        when(visibleA.command()).thenReturn("/a");
        when(visibleA.description()).thenReturn("first");
        when(hidden.visibleInHelp()).thenReturn(false);
        HelpCommandHandler handler = new HelpCommandHandler(List.of(visibleB, hidden, visibleA));

        SendMessage result = handler.handle(messageUpdate(1L, "/help"));

        assertTrue(result.getText().startsWith("Доступные команды:\n"));
        assertTrue(result.getText().contains("/a - first"));
        assertTrue(result.getText().contains("/b - second"));
        assertTrue(result.getText().indexOf("/a - first") < result.getText().indexOf("/b - second"));
    }
}
