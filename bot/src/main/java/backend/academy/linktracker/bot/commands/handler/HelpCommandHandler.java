package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.bot.commands.BotCommands;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HelpCommandHandler implements TelegramCommandHandler {

    public static final String HELP_DESCRIPTION = "Список команд";

    private static final String HELP_HEADER = "Доступные команды:\n";
    private static final String HELP_SEPARATOR = " - ";
    private static final String NEW_LINE = "\n";

    private final List<TelegramCommandHandler> handlers;

    @Override
    public String command() {
        return BotCommands.HELP;
    }

    @Override
    public String description() {
        return HELP_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();

        StringBuilder help = new StringBuilder(HELP_HEADER);

        handlers.stream()
                .filter(TelegramCommandHandler::visibleInHelp)
                .sorted(Comparator.comparing(TelegramCommandHandler::command))
                .forEach(handler -> help.append(handler.command())
                        .append(HELP_SEPARATOR)
                        .append(handler.description())
                        .append(NEW_LINE));

        return new SendMessage(chatId, help.toString());
    }
}
