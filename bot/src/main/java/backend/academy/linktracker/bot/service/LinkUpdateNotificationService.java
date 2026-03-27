package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_DEFAULT_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UPDATE_TEMPLATE;

import backend.academy.linktracker.bot.TelegramApiClient;
import backend.academy.linktracker.bot.dto.scrapper.LinkUpdateRequest;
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
                || request.tgChatIds() == null
                || request.tgChatIds().isEmpty()) {
            log.warn("Skip empty link update request");
            return;
        }

        String description =
                request.description() == null || request.description().isBlank()
                        ? LINK_UPDATE_DEFAULT_DESCRIPTION
                        : request.description();

        String message = LINK_UPDATE_TEMPLATE.formatted(request.url(), description);

        List<Long> chatIds = request.tgChatIds();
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
                        .addKeyValue("linkId", request.id())
                        .addKeyValue("url", request.url())
                        .setCause(exception)
                        .log();
            }
        }

        log.atInfo()
                .addKeyValue("linkId", request.id())
                .addKeyValue("url", request.url())
                .addKeyValue("chatCount", chatIds.size())
                .log("Link update notifications sent");
    }
}
