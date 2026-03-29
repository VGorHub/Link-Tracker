package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.TrackService;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackCommandHandlerTest {

    @Mock
    private TrackService trackService;

    @Test
    void shouldDelegateToTrackService() {
        when(trackService.startTracking(1L)).thenReturn(new SendMessage(1L, "track"));
        TrackCommandHandler handler = new TrackCommandHandler(trackService);

        SendMessage result = handler.handle(messageUpdate(1L, "/track"));

        assertEquals("track", result.getText());
        verify(trackService).startTracking(1L);
    }
}
