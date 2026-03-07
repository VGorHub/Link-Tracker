package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Component;

@Component
public class StartCommandHandler implements TelegramCommandHandler {
    public static final String START_COMMAND = "/start";
    public static final String START_DESCRIPTION = "Начать работу";

    private static final String START_RESPONSE =
            "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    @Override
    public String command() {
        return START_COMMAND;
    }

    @Override
    public String description() {
        return START_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        Long chatId = update.message().chat().id();
        return new SendMessage(chatId.longValue(), START_RESPONSE);
    }
}
