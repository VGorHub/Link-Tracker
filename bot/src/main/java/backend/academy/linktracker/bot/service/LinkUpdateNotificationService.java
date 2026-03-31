package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_TEMPLATE;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.bot.TelegramApiClient;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private final TelegramApiClient telegramApiClient;

    public void notifyChats(LinkUpdateRequest request) {
        if (request == null
                || request.getTgChatIds() == null
                || request.getTgChatIds().isEmpty()) {
            log.warn("Skip empty link update request");
            return;
        }

        String description =
                request.getDescription() == null || request.getDescription().isBlank()
                        ? LINK_UPDATE_DEFAULT_DESCRIPTION
                        : request.getDescription();

        String message = LINK_UPDATE_TEMPLATE.formatted(request.getUrl(), description);

        List<Long> chatIds = request.getTgChatIds();
        for (Long chatId : chatIds) {
            if (chatId == null) {
                continue;
            }

            try {
                telegramApiClient.sendMessage(chatId, message);
            } catch (Exception exception) {
                log.atError()
                        .setMessage("Failed to send link update notification")
                        .addKeyValue("chatId", chatId)
                        .addKeyValue("linkId", request.getId())
                        .addKeyValue("url", request.getUrl())
                        .setCause(exception)
                        .log();
            }
        }

        log.atInfo()
                .addKeyValue("linkId", request.getId())
                .addKeyValue("url", request.getUrl())
                .addKeyValue("chatCount", chatIds.size())
                .log("Link update notifications sent");
    }
}
