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
    private static final String COMMAND_ARGUMENT_SEPARATOR_REGEX = "\\s+";
    private static final int TAG_ARGUMENT_INDEX = 1;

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
        String text = extractText(update);
        long chatId = extractChatId(update);
        return listLinksService.getTrackedLinks(chatId, extractTag(text));
    }

    private String extractTag(String text) {
        String[] parts = text.trim().split(COMMAND_ARGUMENT_SEPARATOR_REGEX, TAG_ARGUMENT_INDEX + 1);
        if (parts.length <= TAG_ARGUMENT_INDEX) {
            return null;
        }

        String tag = parts[TAG_ARGUMENT_INDEX].trim();
        return tag.isEmpty() ? null : tag;
    }

    private String extractText(Update update) {
        if (update.message() != null) {
            return update.message().text();
        }

        return update.editedMessage().text();
    }

    private long extractChatId(Update update) {
        if (update.message() != null) {
            return update.message().chat().id();
        }

        return update.editedMessage().chat().id();
    }
}
