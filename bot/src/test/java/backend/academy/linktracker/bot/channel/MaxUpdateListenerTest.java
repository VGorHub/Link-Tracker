package backend.academy.linktracker.bot.channel;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxBody;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxMessage;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxRecipient;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxUpdate;
import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MaxUpdateListenerTest {

    @Mock
    private MaxApiClient maxApiClient;

    @Mock
    private CommandDispatcher dispatcher;

    private MaxUpdateListener listener;

    @BeforeEach
    void setUp() {
        listener = new MaxUpdateListener(maxApiClient, dispatcher, new ObjectMapper());
    }

    @Test
    void shouldDispatchMaxCommandAndReplyThroughMax() {
        MaxUpdatesResponse response = new MaxUpdatesResponse(
                List.of(new MaxUpdate("message_created", new MaxMessage(new MaxRecipient(42L), new MaxBody("/start")))),
                7L);
        when(maxApiClient.getUpdates(null)).thenReturn(response);
        when(dispatcher.dispatch(any(Update.class))).thenReturn(new SendMessage(42L, "Добро пожаловать!"));

        listener.poll();

        verify(dispatcher).dispatch(any(Update.class));
        verify(maxApiClient).sendMessage(42L, "Добро пожаловать!");
    }
}
