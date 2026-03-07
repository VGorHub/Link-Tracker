package backend.academy.linktracker.bot;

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
            log.atError()
                    .setMessage("Failed to send message")
                    .addKeyValue("errorCode", response.errorCode())
                    .addKeyValue("description", response.description())
                    .log();

        } else {
            log.atDebug()
                    .setMessage("Telegram message sent")
                    .addKeyValue("chatId", sendMessage.getChatId())
                    .addKeyValue("method", "sendMessage")
                    .log();
        }
    }

    public void setMyCommands(BotCommand[] commands) {
        var response = telegramBot.execute(new SetMyCommands(commands));
        if (!response.isOk()) {
            log.atError()
                    .setMessage("Failed to setMyCommands")
                    .addKeyValue("errorCode", response.errorCode())
                    .addKeyValue("description", response.description())
                    .log();
        } else {
            log.atInfo()
                    .setMessage("Telegram commands registered")
                    .addKeyValue("commandCount", commands.length)
                    .addKeyValue("method", "setMyCommands")
                    .log();
        }
    }
}
