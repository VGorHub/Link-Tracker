package backend.academy.linktracker.bot.commands;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandDispatcher {
    private static final String COMMAND_SEPARATOR_REGEX = "\\s+";
    private static final int COMMAND_INDEX = 0;

    private final List<TelegramCommandHandler> handlers;
    private final UnknownCommandHandler unknownHandler;

    public SendMessage dispatch(Update update) {
        Long chatId = extractChatId(update);

        if (chatId == null) {
            log.atWarn().addKeyValue("updateId", update.updateId()).log("Update without chatId");
            return null;
        }

        if (update.message() == null || update.message().text() == null) {
            return unknownHandler.handle(chatId);
        }

        String command = extractCommand(update.message().text());

        for (TelegramCommandHandler handler : handlers) {
            if (handler.supports(command)) {
                return handler.handle(update);
            }
        }

        return unknownHandler.handle(update.message().chat().id());
    }

    private String extractCommand(String text) {
        return text.trim().split(COMMAND_SEPARATOR_REGEX)[COMMAND_INDEX];
    }

    private Long extractChatId(Update update) {

        if (update.message() != null) return update.message().chat().id();

        if (update.editedMessage() != null) return update.editedMessage().chat().id();

        if (update.callbackQuery() != null
            && update.callbackQuery().maybeInaccessibleMessage() != null
            && update.callbackQuery().maybeInaccessibleMessage().chat() != null) {

            return update.callbackQuery()
                .maybeInaccessibleMessage()
                .chat()
                .id();
        }

        return null;
    }
}
