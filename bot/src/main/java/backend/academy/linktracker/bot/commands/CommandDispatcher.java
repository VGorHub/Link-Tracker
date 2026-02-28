package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommandDispatcher {
    private static final String COMMAND_SEPARATOR_REGEX = "\\s+";
    private static final int COMMAND_INDEX = 0;

    private final List<TelegramCommandHandler> handlers;
    private final UnknownCommandHandler unknownHandler;

    public SendMessage dispatch(Update update) {

        if (update.message() == null || update.message().text() == null) {
            return unknownHandler.handle(update.message().chat().id());
        }

        String command = extractCommand(update.message().text());

        for (TelegramCommandHandler handler : handlers) {
            if (handler.supports(command)) {
                return handler.handle(update);
            }
        }

        return unknownHandler.handle(update.message().chat().id());
    }

    private String extractCommand(String text) {
        return text.trim().split(COMMAND_SEPARATOR_REGEX)[COMMAND_INDEX];
    }
}
