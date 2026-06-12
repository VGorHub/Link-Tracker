package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.max", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
public class MaxUpdateListener {

    private static final String BOT_STARTED_UPDATE_TYPE = "bot_started";

    private final MaxApiClient maxApiClient;
    private final CommandDispatcher dispatcher;

    private Long marker;

    @Scheduled(fixedDelayString = "${app.max.poll-interval:2s}")
    void poll() {
        try {
            MaxUpdatesResponse response = maxApiClient.getUpdates(marker);
            if (response == null) {
                return;
            }

            if (response.updates() != null) {
                response.updates().forEach(this::handleUpdate);
            }
            if (response.marker() != null) {
                marker = response.marker();
            }
        } catch (Exception exception) {
            log.atWarn().setMessage("MAX getUpdates failed").setCause(exception).log();
        }
    }

    private void handleUpdate(MaxUpdatesResponse.MaxUpdate update) {
        Long chatId = update.chatId();
        String text = resolveText(update);

        if (chatId == null || text == null || text.isBlank()) {
            return;
        }

        try {
            Update telegramUpdate = SyntheticTelegramUpdates.fromText(chatId, text);
            SendMessage response = dispatcher.dispatch(telegramUpdate, ChatChannel.MAX);

            if (response != null) {
                Object responseText = response.getParameters().get("text");
                if (responseText != null) {
                    maxApiClient.sendMessage(chatId, responseText.toString());
                }
            }
        } catch (Exception exception) {
            log.atError()
                    .setMessage("Failed to handle MAX update")
                    .setCause(exception)
                    .log();
        }
    }

    private String resolveText(MaxUpdatesResponse.MaxUpdate update) {
        if (BOT_STARTED_UPDATE_TYPE.equals(update.updateType())) {
            return BotCommands.START;
        }
        return update.text();
    }
}
