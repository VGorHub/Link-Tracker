package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.messages.BotMessages.SOURCES_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.SOURCES_HEADER;
import static backend.academy.linktracker.bot.messages.BotMessages.SOURCES_ITEM_TEMPLATE;
import static backend.academy.linktracker.bot.messages.BotMessages.SOURCES_UNAVAILABLE_RESPONSE;

import backend.academy.linktracker.api.dto.ListSourcesResponse;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SourcesCommandHandler implements TelegramCommandHandler {

    private final ScrapperClient scrapperClient;

    @Override
    public String command() {
        return BotCommands.SOURCES;
    }

    @Override
    public String description() {
        return SOURCES_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();

        try {
            ListSourcesResponse response = scrapperClient.getSources();
            if (response == null || response.getSources().isEmpty()) {
                return new SendMessage(chatId, SOURCES_UNAVAILABLE_RESPONSE);
            }

            StringBuilder message = new StringBuilder(SOURCES_HEADER);
            response.getSources()
                    .forEach(source -> message.append(SOURCES_ITEM_TEMPLATE.formatted(
                            source.getName(), source.getDescription(), source.getExample())));

            return new SendMessage(chatId, message.toString());
        } catch (ScrapperClientException exception) {
            return new SendMessage(chatId, SOURCES_UNAVAILABLE_RESPONSE);
        }
    }
}
