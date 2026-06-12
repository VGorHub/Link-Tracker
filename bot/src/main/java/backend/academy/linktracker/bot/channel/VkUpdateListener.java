package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.commands.CommandDispatcher;
import backend.academy.linktracker.bot.properties.VkProperties;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(prefix = "app.vk", name = "enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class VkUpdateListener {

    private static final String MESSAGE_NEW_UPDATE_TYPE = "message_new";
    private static final int LONG_POLL_OUTDATED_HISTORY = 1;

    private final VkApiClient vkApiClient;
    private final CommandDispatcher dispatcher;
    private final VkProperties vkProperties;

    private String server;
    private String key;
    private String ts;

    @Scheduled(fixedDelayString = "${app.vk.poll-interval:1s}")
    void poll() {
        if (!vkProperties.hasToken()) {
            return;
        }

        try {
            if (server == null) {
                initLongPollServer();
            }

            VkUpdatesResponse response = vkApiClient.getUpdates(server, key, ts);
            if (response == null) {
                return;
            }

            if (response.failed() != null) {
                handleLongPollFailure(response);
                return;
            }

            if (response.updates() != null) {
                response.updates().forEach(this::handleUpdate);
            }
            if (response.ts() != null) {
                ts = response.ts();
            }
        } catch (Exception exception) {
            server = null;
            log.atWarn().setMessage("VK long poll failed").setCause(exception).log();
        }
    }

    private void initLongPollServer() {
        VkLongPollServerResponse response = vkApiClient.getLongPollServer();
        if (response == null || response.response() == null) {
            throw new IllegalStateException("VK не вернул параметры Long Poll сервера: " + describeFailure(response));
        }

        server = response.response().server();
        key = response.response().key();
        ts = response.response().ts();
        log.atInfo().addKeyValue("server", server).log("VK long poll server initialized");
    }

    private String describeFailure(VkLongPollServerResponse response) {
        if (response != null && response.error() != null) {
            return "ошибка VK %s: %s"
                    .formatted(response.error().errorCode(), response.error().errorMsg());
        }
        return "пустой ответ";
    }

    private void handleLongPollFailure(VkUpdatesResponse response) {
        if (response.failed() == LONG_POLL_OUTDATED_HISTORY && response.ts() != null) {
            ts = response.ts();
            return;
        }

        server = null;
    }

    private void handleUpdate(VkUpdatesResponse.VkUpdate update) {
        if (!MESSAGE_NEW_UPDATE_TYPE.equals(update.type())) {
            return;
        }

        Long peerId = update.peerId();
        String text = update.text();

        if (peerId == null || text == null || text.isBlank()) {
            return;
        }

        try {
            Update telegramUpdate = SyntheticTelegramUpdates.fromText(peerId, text);
            SendMessage response = dispatcher.dispatch(telegramUpdate, ChatChannel.VK);

            if (response != null) {
                Object responseText = response.getParameters().get("text");
                if (responseText != null) {
                    vkApiClient.sendMessage(peerId, responseText.toString());
                }
            }
        } catch (Exception exception) {
            log.atError()
                    .setMessage("Failed to handle VK update")
                    .setCause(exception)
                    .log();
        }
    }
}
