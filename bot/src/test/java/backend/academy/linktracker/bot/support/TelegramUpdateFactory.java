package backend.academy.linktracker.bot.support;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;

public final class TelegramUpdateFactory {

    private TelegramUpdateFactory() {}

    public static Update messageUpdate(long chatId, String text) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(update.message()).thenReturn(message);
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(chatId);
        lenient().when(message.text()).thenReturn(text);
        return update;
    }

    public static Update editedMessageUpdate(long chatId, String text) {
        Update update = mock(Update.class);
        Message message = mock(Message.class);
        Chat chat = mock(Chat.class);
        when(update.editedMessage()).thenReturn(message);
        when(message.chat()).thenReturn(chat);
        when(chat.id()).thenReturn(chatId);
        lenient().when(message.text()).thenReturn(text);
        return update;
    }

    public static Update withoutChatUpdate() {
        return mock(Update.class);
    }
}
