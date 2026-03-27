package backend.academy.linktracker.bot.commands.handler;

import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class UnknownCommandHandler {
    private static final String UNKNOWN_RESPONSE = "Неизвестная команда. Используйте /help.";

    public SendMessage handle(Long chatId) {
        return new SendMessage(chatId.longValue(), UNKNOWN_RESPONSE);
    }
}
