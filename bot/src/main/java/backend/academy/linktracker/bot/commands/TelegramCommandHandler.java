package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public interface TelegramCommandHandler {

    String command();

    String description();

    SendMessage handle(Update update);

    default boolean supports(String command) {
        return command().equals(command);
    }
}
