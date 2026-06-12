package backend.academy.linktracker.bot;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import com.pengrad.telegrambot.response.SendResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelegramApiClientTest {

    @Mock
    private TelegramBot telegramBot;

    @Mock
    private SendResponse sendResponse;

    @Mock
    private BaseResponse baseResponse;

    @InjectMocks
    private TelegramApiClient client;

    @Test
    void shouldSendMessageByChatIdAndText() {
        when(sendResponse.isOk()).thenReturn(true);
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(sendResponse);

        client.sendMessage(1L, "Привет");

        verify(telegramBot).execute(any(SendMessage.class));
    }

    @Test
    void shouldSendPreparedMessage() {
        when(sendResponse.isOk()).thenReturn(true);
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(sendResponse);

        client.sendMessage(new SendMessage(1L, "Привет"));

        verify(telegramBot).execute(any(SendMessage.class));
    }

    @Test
    void shouldLogErrorWhenSendFails() {
        when(sendResponse.isOk()).thenReturn(false);
        when(sendResponse.errorCode()).thenReturn(403);
        when(sendResponse.description()).thenReturn("Forbidden");
        when(telegramBot.execute(any(SendMessage.class))).thenReturn(sendResponse);

        client.sendMessage(1L, "Привет");

        verify(telegramBot).execute(any(SendMessage.class));
    }

    @Test
    void shouldRegisterBotCommands() {
        when(baseResponse.isOk()).thenReturn(true);
        when(telegramBot.execute(any(SetMyCommands.class))).thenReturn(baseResponse);

        client.setMyCommands(new BotCommand[] {new BotCommand("start", "Начать работу")});

        verify(telegramBot).execute(any(SetMyCommands.class));
    }

    @Test
    void shouldLogErrorWhenCommandRegistrationFails() {
        when(baseResponse.isOk()).thenReturn(false);
        when(baseResponse.errorCode()).thenReturn(400);
        when(baseResponse.description()).thenReturn("Bad request");
        when(telegramBot.execute(any(SetMyCommands.class))).thenReturn(baseResponse);

        client.setMyCommands(new BotCommand[] {new BotCommand("start", "Начать работу")});

        verify(telegramBot).execute(any(SetMyCommands.class));
    }
}
