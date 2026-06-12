package backend.academy.linktracker.bot;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.withoutChatUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TelegramUpdateListenerRegistratorTest {

    @Mock
    private TelegramBot telegramBot;

    @Mock
    private CommandDispatcher dispatcher;

    @Mock
    private TelegramApiClient telegramApiClient;

    @InjectMocks
    private TelegramUpdateListenerRegistrator registrator;

    @Test
    void shouldDispatchUpdateAndSendResponse() {
        Update update = messageUpdate(1L, "/start");
        SendMessage response = new SendMessage(1L, "Добро пожаловать!");
        when(dispatcher.dispatch(update)).thenReturn(response);

        int result = registrator.process(List.of(update));

        assertEquals(UpdatesListener.CONFIRMED_UPDATES_ALL, result);
        verify(telegramApiClient).sendMessage(response);
    }

    @Test
    void shouldSkipUpdateWithoutMessage() {
        Update update = withoutChatUpdate();

        registrator.process(List.of(update));

        verify(dispatcher, never()).dispatch(any(Update.class));
        verify(telegramApiClient, never()).sendMessage(any(SendMessage.class));
    }

    @Test
    void shouldNotSendAnythingWhenDispatcherReturnsNull() {
        Update update = messageUpdate(1L, "просто текст");
        when(dispatcher.dispatch(update)).thenReturn(null);

        registrator.process(List.of(update));

        verify(telegramApiClient, never()).sendMessage(any(SendMessage.class));
    }

    @Test
    void shouldSurviveDispatcherFailure() {
        Update update = messageUpdate(1L, "/start");
        when(dispatcher.dispatch(update)).thenThrow(new RuntimeException("boom"));

        int result = registrator.process(List.of(update));

        assertEquals(UpdatesListener.CONFIRMED_UPDATES_ALL, result);
    }
}
