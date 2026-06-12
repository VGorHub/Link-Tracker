package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.api.dto.ChatChannel;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public interface TelegramCommandHandler {

    String command();

    String description();

    SendMessage handle(Update update);

    default SendMessage handle(Update update, ChatChannel channel) {
        return handle(update);
    }

    default boolean supports(String incomingCommand) {
        return command().equals(incomingCommand);
    }

    default boolean visibleInHelp() {
        return true;
    }
}
