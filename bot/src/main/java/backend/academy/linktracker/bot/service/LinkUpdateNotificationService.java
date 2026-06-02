package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_PROCESSED_TEMPLATE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_TEMPLATE;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.bot.TelegramApiClient;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private static final String SENT_NOTIFICATION_METRIC = "sent_notification";

    private final TelegramApiClient telegramApiClient;
    private final MeterRegistry meterRegistry;

    public void notifyChats(ProcessedLinkUpdate update) {
        if (update == null
                || update.getTgChatIds() == null
                || update.getTgChatIds().isEmpty()) {
            log.warn("Skip empty processed link update");
            return;
        }

        String message = LINK_UPDATE_PROCESSED_TEMPLATE.formatted(
                update.getPriority(), update.getUrl(), resolveDescription(update.getDescription()));

        sendToChats(update.getId(), update.getUrl(), update.getTgChatIds(), message);
    }

    /**
     * @deprecated Деактивирован после интеграции AI Agent: уведомления приходят из топика
     *     link.processed-updates как ProcessedLinkUpdate. Оставлен для примера приём LinkUpdateRequest от
     *     прямого транспорта scrapper->bot (HTTP /updates и топик link-updates).
     */
    @Deprecated(forRemoval = false)
    public void notifyChats(LinkUpdateRequest request) {
        if (request == null
                || request.getTgChatIds() == null
                || request.getTgChatIds().isEmpty()) {
            log.warn("Skip empty link update request");
            return;
        }

        String message = LINK_UPDATE_TEMPLATE.formatted(request.getUrl(), resolveDescription(request.getDescription()));

        sendToChats(request.getId(), request.getUrl(), request.getTgChatIds(), message);
    }

    private void sendToChats(Long linkId, String url, List<Long> chatIds, String message) {
        for (Long chatId : chatIds) {
            if (chatId == null) {
                continue;
            }

            try {
                telegramApiClient.sendMessage(chatId, message);
                meterRegistry.counter(SENT_NOTIFICATION_METRIC).increment();
            } catch (Exception exception) {
                log.atError()
                        .setMessage("Failed to send link update notification")
                        .addKeyValue("chatId", chatId)
                        .addKeyValue("linkId", linkId)
                        .addKeyValue("url", url)
                        .setCause(exception)
                        .log();
            }
        }

        log.atInfo()
                .addKeyValue("linkId", linkId)
                .addKeyValue("url", url)
                .addKeyValue("chatCount", chatIds.size())
                .log("Link update notifications sent");
    }

    private static String resolveDescription(String description) {
        return description.isBlank() ? LINK_UPDATE_DEFAULT_DESCRIPTION : description;
    }
}
