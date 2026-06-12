package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.messages.BotMessages.ALREADY_REGISTERED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.START_DESCRIPTION;
import static backend.academy.linktracker.bot.messages.BotMessages.START_RESPONSE;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartCommandHandler implements TelegramCommandHandler {

    private final ScrapperClient scrapperClient;

    @Override
    public String command() {
        return BotCommands.START;
    }

    @Override
    public String description() {
        return START_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        return handle(update, ChatChannel.TELEGRAM);
    }

    @Override
    public SendMessage handle(Update update, ChatChannel channel) {
        long chatId = update.message().chat().id();

        try {
            scrapperClient.registerChat(chatId, channel);
            return new SendMessage(chatId, START_RESPONSE);
        } catch (ScrapperClientException exception) {
            if (exception.getStatusCode() == 409) {
                return new SendMessage(chatId, ALREADY_REGISTERED_RESPONSE);
            }

            return new SendMessage(chatId, "Не удалось зарегистрировать чат. Попробуйте позже.");
        }
    }
}
