package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.commands.CommandDispatcher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.utility.BotUtils;
import java.util.Map;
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

    private final MaxApiClient maxApiClient;
    private final CommandDispatcher dispatcher;
    private final ObjectMapper objectMapper;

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
        String text = update.text();

        if (chatId == null || text == null || text.isBlank()) {
            return;
        }

        try {
            Update telegramUpdate = BotUtils.parseUpdate(toTelegramUpdateJson(chatId, text));
            SendMessage response = dispatcher.dispatch(telegramUpdate);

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

    private String toTelegramUpdateJson(long chatId, String text) throws JsonProcessingException {
        Map<String, Object> chat = Map.of("id", chatId, "type", "private");
        Map<String, Object> message = Map.of("message_id", 0, "date", 0, "chat", chat, "text", text);
        Map<String, Object> update = Map.of("update_id", 0, "message", message);
        return objectMapper.writeValueAsString(update);
    }
}
