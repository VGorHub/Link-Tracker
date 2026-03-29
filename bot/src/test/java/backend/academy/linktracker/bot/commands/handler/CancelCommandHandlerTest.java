package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.CancelService;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CancelCommandHandlerTest {

    @Mock
    private CancelService cancelService;

    @Test
    void shouldDelegateToCancelService() {
        when(cancelService.cancel(1L)).thenReturn(new SendMessage(1L, "cancel"));
        CancelCommandHandler handler = new CancelCommandHandler(cancelService);

        SendMessage result = handler.handle(messageUpdate(1L, "/cancel"));

        assertEquals("cancel", result.getText());
        verify(cancelService).cancel(1L);
    }
}
