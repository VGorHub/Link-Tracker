package backend.academy.linktracker.bot.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxBody;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxMessage;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxRecipient;
import backend.academy.linktracker.bot.channel.MaxUpdatesResponse.MaxUpdate;
import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
        listener = new MaxUpdateListener(maxApiClient, dispatcher);
    }

    @Test
    void shouldDispatchMaxCommandAndReplyThroughMax() {
        MaxUpdatesResponse response = new MaxUpdatesResponse(
                List.of(new MaxUpdate(
                        "message_created", null, new MaxMessage(new MaxRecipient(42L), new MaxBody("/start")))),
                7L);
        when(maxApiClient.getUpdates(null)).thenReturn(response);
        when(dispatcher.dispatch(any(Update.class), eq(ChatChannel.MAX)))
                .thenReturn(new SendMessage(42L, "Добро пожаловать!"));

        listener.poll();

        verify(dispatcher).dispatch(any(Update.class), eq(ChatChannel.MAX));
        verify(maxApiClient).sendMessage(42L, "Добро пожаловать!");
    }

    @Test
    void shouldDispatchStartCommandOnBotStartedUpdate() {
        MaxUpdatesResponse response = new MaxUpdatesResponse(List.of(new MaxUpdate("bot_started", 42L, null)), 7L);
        when(maxApiClient.getUpdates(null)).thenReturn(response);
        when(dispatcher.dispatch(any(Update.class), eq(ChatChannel.MAX)))
                .thenReturn(new SendMessage(42L, "Добро пожаловать!"));

        listener.poll();

        ArgumentCaptor<Update> updateCaptor = ArgumentCaptor.forClass(Update.class);
        verify(dispatcher).dispatch(updateCaptor.capture(), eq(ChatChannel.MAX));
        Update dispatched = updateCaptor.getValue();
        assertEquals("/start", dispatched.message().text());
        assertEquals(42L, dispatched.message().chat().id());
        verify(maxApiClient).sendMessage(42L, "Добро пожаловать!");
    }

    @Test
    void shouldUseMarkerFromPreviousPoll() {
        when(maxApiClient.getUpdates(null)).thenReturn(new MaxUpdatesResponse(List.of(), 7L));

        listener.poll();
        listener.poll();

        verify(maxApiClient).getUpdates(7L);
    }

    @Test
    void shouldSkipUpdateWithoutText() {
        MaxUpdatesResponse response = new MaxUpdatesResponse(
                List.of(new MaxUpdate("message_created", null, new MaxMessage(new MaxRecipient(42L), null))), 7L);
        when(maxApiClient.getUpdates(null)).thenReturn(response);

        listener.poll();

        verify(dispatcher, never()).dispatch(any(Update.class), any(ChatChannel.class));
    }

    @Test
    void shouldSurviveGetUpdatesFailure() {
        when(maxApiClient.getUpdates(null)).thenThrow(new RuntimeException("MAX is down"));

        listener.poll();

        verify(dispatcher, never()).dispatch(any(Update.class), any(ChatChannel.class));
    }
}
