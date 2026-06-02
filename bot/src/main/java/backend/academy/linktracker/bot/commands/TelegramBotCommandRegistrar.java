package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.bot.TelegramApiClient;
import backend.academy.linktracker.bot.commands.handler.TelegramCommandHandler;
import com.pengrad.telegrambot.model.BotCommand;
import jakarta.annotation.PostConstruct;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramBotCommandRegistrar {

    private final TelegramApiClient telegramApiClient;
    private final List<TelegramCommandHandler> handlers;

    @PostConstruct
    void registerCommands() {
        BotCommand[] commands = handlers.stream()
                .filter(TelegramCommandHandler::visibleInHelp)
                .sorted(Comparator.comparing(TelegramCommandHandler::command))
                .map(handler -> new BotCommand(handler.command(), handler.description()))
                .toArray(BotCommand[]::new);

        try {
            telegramApiClient.setMyCommands(commands);
            log.info("Telegram commands were sent to Telegram API");
        } catch (Exception exception) {
            log.atWarn()
                    .setCause(exception)
                    .log("Failed to register Telegram commands on startup, bot continues without them");
        }
    }
}
