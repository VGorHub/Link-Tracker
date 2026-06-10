package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "app.telegram.update-listener",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true)
@RequiredArgsConstructor
public class TelegramUpdateListenerRegistrator implements UpdatesListener {

    private final TelegramBot telegramBot;
    private final CommandDispatcher dispatcher;
    private final TelegramApiClient telegramApiClient;

    @PostConstruct
    void start() {
        telegramBot.setUpdatesListener(this);
        log.info("Telegram long-polling started");
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(this::handleUpdate);
        return CONFIRMED_UPDATES_ALL;
    }

    private void handleUpdate(Update update) {
        try {
            Message message = update.message();
            if (message == null || message.chat() == null) {
                log.debug("Skip update without message/chat");
                return;
            }

            SendMessage sendMessage = dispatcher.dispatch(update);
            if (sendMessage != null) {
                telegramApiClient.sendMessage(sendMessage);
            }

            log.info("Update handled");
        } catch (Exception e) {
            log.error("Failed to handle update", e);
        }
    }
}
