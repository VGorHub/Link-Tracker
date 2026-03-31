package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.EMPTY_LIST_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LIST_HEADER;

import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListLinksService {

    private final ScrapperClient scrapperClient;

    public SendMessage getTrackedLinks(long chatId) {
        return getTrackedLinks(chatId, null);
    }

    public SendMessage getTrackedLinks(long chatId, String tag) {
        try {
            ListLinksResponse trackedLinks = scrapperClient.getLinks(chatId, tag);

            if (trackedLinks == null || trackedLinks.getLinks().isEmpty()) {
                return new SendMessage(chatId, EMPTY_LIST_RESPONSE);
            }

            StringBuilder response = new StringBuilder(LIST_HEADER);

            for (int i = 0; i < trackedLinks.getLinks().size(); i++) {
                LinkResponse trackedLink = trackedLinks.getLinks().get(i);

                response.append(i + 1).append(". ").append(trackedLink.getUrl());

                if (trackedLink.getTags() != null && !trackedLink.getTags().isEmpty()) {
                    response.append(" [теги: ")
                            .append(String.join(", ", trackedLink.getTags()))
                            .append("]");
                }

                response.append('\n');
            }

            return new SendMessage(chatId, response.toString());
        } catch (ScrapperClientException exception) {
            if (exception.getStatusCode() == 404) {
                return new SendMessage(chatId, "Чат не зарегистрирован. Используйте /start.");
            }

            return new SendMessage(chatId, "Не удалось получить список ссылок. Попробуйте позже.");
        }
    }
}
