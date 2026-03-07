package backend.academy.linktracker.bot;

import static net.logstash.logback.argument.StructuredArguments.kv;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramApiClient {
    private final TelegramBot telegramBot;

    public void sendMessage(SendMessage sendMessage) {
        var response = telegramBot.execute(sendMessage);

        if (!response.isOk()) {
            log.error(
                    "Failed to send telegram message",
                    kv("method", "sendMessage"),
                    kv("chatId", sendMessage.getChatId()),
                    kv("errorCode", response.errorCode()),
                    kv("description", response.description()));
            return;
        }

        log.debug("Telegram message sent", kv("method", "sendMessage"), kv("chatId", sendMessage.getChatId()));
    }

    public void setMyCommands(BotCommand[] commands) {
        var response = telegramBot.execute(new SetMyCommands(commands));

        if (!response.isOk()) {
            log.error(
                    "Failed to set telegram commands",
                    kv("method", "setMyCommands"),
                    kv("commandCount", commands.length),
                    kv("errorCode", response.errorCode()),
                    kv("description", response.description()));
            return;
        }

        log.info("Telegram commands registered", kv("method", "setMyCommands"), kv("commandCount", commands.length));
    }
}
