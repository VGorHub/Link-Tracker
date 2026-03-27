package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.EMPTY_LIST_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LIST_HEADER;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.dto.scrapper.LinkResponse;
import backend.academy.linktracker.bot.dto.scrapper.ListLinksResponse;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListLinksService {

    private final ScrapperClient scrapperClient;

    public SendMessage getTrackedLinks(long chatId) {
        try {
            ListLinksResponse trackedLinks = scrapperClient.getLinks(chatId);

            if (trackedLinks == null
                    || trackedLinks.links() == null
                    || trackedLinks.links().isEmpty()) {
                return new SendMessage(chatId, EMPTY_LIST_RESPONSE);
            }

            StringBuilder response = new StringBuilder(LIST_HEADER);

            for (int i = 0; i < trackedLinks.links().size(); i++) {
                LinkResponse trackedLink = trackedLinks.links().get(i);

                response.append(i + 1).append(". ").append(trackedLink.url());

                if (trackedLink.tags() != null && !trackedLink.tags().isEmpty()) {
                    response.append(" [теги: ")
                            .append(String.join(", ", trackedLink.tags()))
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
