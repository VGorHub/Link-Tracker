package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_PROCESSED_TEMPLATE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_TEMPLATE;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.api.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.api.dto.UpdateRecipient;
import backend.academy.linktracker.bot.channel.NotificationChannel;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private static final String SENT_NOTIFICATION_METRIC = "sent_notification";

    private final List<NotificationChannel> notificationChannels;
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

        if (update.getRecipients() != null && !update.getRecipients().isEmpty()) {
            sendToRecipients(update.getId(), update.getUrl(), update.getRecipients(), message);
            return;
        }

        sendToChats(update.getId(), update.getUrl(), update.getTgChatIds(), message);
    }

    private void sendToRecipients(Long linkId, String url, List<UpdateRecipient> recipients, String message) {
        Map<String, NotificationChannel> channelsByName = notificationChannels.stream()
                .filter(NotificationChannel::enabled)
                .collect(Collectors.toMap(NotificationChannel::name, Function.identity()));

        for (UpdateRecipient recipient : recipients) {
            if (recipient == null || recipient.getChatId() == null || recipient.getChannel() == null) {
                continue;
            }

            String channelName = recipient.getChannel().getValue().toLowerCase(Locale.ROOT);
            NotificationChannel channel = channelsByName.get(channelName);

            if (channel == null) {
                log.atWarn()
                        .addKeyValue("channel", channelName)
                        .addKeyValue("chatId", recipient.getChatId())
                        .addKeyValue("linkId", linkId)
                        .log("Notification channel is not available");
                continue;
            }

            try {
                channel.sendMessage(recipient.getChatId(), message);
                meterRegistry
                        .counter(SENT_NOTIFICATION_METRIC, "channel", channel.name())
                        .increment();
            } catch (Exception exception) {
                log.atError()
                        .setMessage("Failed to send link update notification")
                        .addKeyValue("channel", channel.name())
                        .addKeyValue("chatId", recipient.getChatId())
                        .addKeyValue("linkId", linkId)
                        .addKeyValue("url", url)
                        .setCause(exception)
                        .log();
            }
        }

        log.atInfo()
                .addKeyValue("linkId", linkId)
                .addKeyValue("url", url)
                .addKeyValue("recipientCount", recipients.size())
                .log("Link update notifications sent");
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
        List<NotificationChannel> activeChannels = notificationChannels.stream()
                .filter(NotificationChannel::enabled)
                .toList();

        for (Long chatId : chatIds) {
            if (chatId == null) {
                continue;
            }

            for (NotificationChannel channel : activeChannels) {
                try {
                    channel.sendMessage(chatId, message);
                    meterRegistry
                            .counter(SENT_NOTIFICATION_METRIC, "channel", channel.name())
                            .increment();
                } catch (Exception exception) {
                    log.atError()
                            .setMessage("Failed to send link update notification")
                            .addKeyValue("channel", channel.name())
                            .addKeyValue("chatId", chatId)
                            .addKeyValue("linkId", linkId)
                            .addKeyValue("url", url)
                            .setCause(exception)
                            .log();
                }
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
