package backend.academy.linktracker.bot;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TelegramApiClient {
    private final TelegramBot telegramBot;

    @PostConstruct
    void check() {
        if (telegramBot == null) {
            throw new IllegalStateException("telegramBot was not injected");
        }
    }

    public void sendMessage(SendMessage sendMessage) {
        var response = telegramBot.execute(sendMessage);

        if (!response.isOk()) {
            log.error(
                    "Failed to send message: errorCode={}, description={}",
                    response.errorCode(),
                    response.description());
        } else {
            log.debug("Message sent successfully: chatId={}", sendMessage.getChatId());
        }
    }

    public void setMyCommands(BotCommand[] commands) {
        var response = telegramBot.execute(new SetMyCommands(commands));
        if (!response.isOk()) {
            log.error(
                    "Failed to setMyCommands: errorCode={}, description={}",
                    response.errorCode(),
                    response.description());
        } else {
            log.info("Bot commands registered: count={}", commands.length);
        }
    }
}
