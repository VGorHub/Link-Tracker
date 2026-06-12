package backend.academy.linktracker.bot.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.channel.VkUpdatesResponse.VkMessage;
import backend.academy.linktracker.bot.channel.VkUpdatesResponse.VkUpdate;
import backend.academy.linktracker.bot.channel.VkUpdatesResponse.VkUpdateObject;
import backend.academy.linktracker.bot.commands.CommandDispatcher;
import backend.academy.linktracker.bot.properties.VkProperties;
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
class VkUpdateListenerTest {

    private static final VkLongPollServerResponse SERVER_RESPONSE = new VkLongPollServerResponse(
            new VkLongPollServerResponse.LongPollServer("key", "https://lp.vk.com/wh1", "10"), null);

    @Mock
    private VkApiClient vkApiClient;

    @Mock
    private CommandDispatcher dispatcher;

    private VkProperties vkProperties;
    private VkUpdateListener listener;

    @BeforeEach
    void setUp() {
        vkProperties = new VkProperties();
        vkProperties.setEnabled(true);
        vkProperties.setToken("test-token");
        listener = new VkUpdateListener(vkApiClient, dispatcher, vkProperties);
    }

    @Test
    void shouldSkipPollingWithoutToken() {
        vkProperties.setToken(" ");

        listener.poll();

        verifyNoInteractions(vkApiClient, dispatcher);
    }

    @Test
    void shouldDispatchVkMessageAndReplyThroughVk() {
        when(vkApiClient.getLongPollServer()).thenReturn(SERVER_RESPONSE);
        when(vkApiClient.getUpdates("https://lp.vk.com/wh1", "key", "10"))
                .thenReturn(new VkUpdatesResponse(
                        "11",
                        null,
                        List.of(new VkUpdate("message_new", new VkUpdateObject(new VkMessage(42L, "/start"))))));
        when(dispatcher.dispatch(any(Update.class), eq(ChatChannel.VK)))
                .thenReturn(new SendMessage(42L, "Добро пожаловать!"));

        listener.poll();

        ArgumentCaptor<Update> updateCaptor = ArgumentCaptor.forClass(Update.class);
        verify(dispatcher).dispatch(updateCaptor.capture(), eq(ChatChannel.VK));
        assertEquals("/start", updateCaptor.getValue().message().text());
        assertEquals(42L, updateCaptor.getValue().message().chat().id());
        verify(vkApiClient).sendMessage(42L, "Добро пожаловать!");
    }

    @Test
    void shouldAdvanceTsBetweenPolls() {
        when(vkApiClient.getLongPollServer()).thenReturn(SERVER_RESPONSE);
        when(vkApiClient.getUpdates("https://lp.vk.com/wh1", "key", "10"))
                .thenReturn(new VkUpdatesResponse("11", null, List.of()));
        when(vkApiClient.getUpdates("https://lp.vk.com/wh1", "key", "11"))
                .thenReturn(new VkUpdatesResponse("12", null, List.of()));

        listener.poll();
        listener.poll();

        verify(vkApiClient, times(1)).getLongPollServer();
        verify(vkApiClient).getUpdates("https://lp.vk.com/wh1", "key", "11");
    }

    @Test
    void shouldReinitServerOnOutdatedKey() {
        when(vkApiClient.getLongPollServer()).thenReturn(SERVER_RESPONSE);
        when(vkApiClient.getUpdates("https://lp.vk.com/wh1", "key", "10"))
                .thenReturn(new VkUpdatesResponse(null, 2, null))
                .thenReturn(new VkUpdatesResponse("11", null, List.of()));

        listener.poll();
        listener.poll();

        verify(vkApiClient, times(2)).getLongPollServer();
    }

    @Test
    void shouldIgnoreNonMessageUpdates() {
        when(vkApiClient.getLongPollServer()).thenReturn(SERVER_RESPONSE);
        when(vkApiClient.getUpdates("https://lp.vk.com/wh1", "key", "10"))
                .thenReturn(new VkUpdatesResponse("11", null, List.of(new VkUpdate("message_typing_state", null))));

        listener.poll();

        verify(dispatcher, never()).dispatch(any(Update.class), any(ChatChannel.class));
    }

    @Test
    void shouldSurviveLongPollFailure() {
        when(vkApiClient.getLongPollServer()).thenThrow(new RuntimeException("VK is down"));

        listener.poll();

        verify(dispatcher, never()).dispatch(any(Update.class), any(ChatChannel.class));
    }

    @Test
    void shouldSurviveVkErrorOnServerInit() {
        when(vkApiClient.getLongPollServer())
                .thenReturn(new VkLongPollServerResponse(null, new VkApiError(100, "invalid group_id")));

        listener.poll();

        verify(dispatcher, never()).dispatch(any(Update.class), any(ChatChannel.class));
        verify(vkApiClient, never()).getUpdates(any(), any(), any());
    }
}
