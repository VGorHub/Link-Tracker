package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.service.ListLinksService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListCommandHandler implements TelegramCommandHandler {

    public static final String LIST_DESCRIPTION = "Показать отслеживаемые ссылки";

    private final ListLinksService listLinksService;

    @Override
    public String command() {
        return BotCommands.LIST;
    }

    @Override
    public String description() {
        return LIST_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return listLinksService.getTrackedLinks(chatId);
    }
}
