package backend.academy.linktracker.bot.commands;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.commands.handler.TelegramCommandHandler;
import backend.academy.linktracker.bot.commands.handler.UnknownCommandHandler;
import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import backend.academy.linktracker.bot.service.DialogMessageService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandDispatcher {
    private static final String COMMAND_PREFIX = "/";
    private static final String COMMAND_SEPARATOR_REGEX = "\\s+";
    private static final int COMMAND_INDEX = 0;

    private final List<TelegramCommandHandler> handlers;
    private final UnknownCommandHandler unknownHandler;
    private final DialogSessionRepository dialogSessionRepository;
    private final DialogMessageService dialogMessageService;
    private final MeterRegistry meterRegistry;

    public SendMessage dispatch(Update update) {
        return dispatch(update, ChatChannel.TELEGRAM);
    }

    public SendMessage dispatch(Update update, ChatChannel channel) {
        Long chatId = extractChatId(update);

        if (chatId == null) {
            log.atWarn().addKeyValue("updateId", update.updateId()).log("Update without chatId");
            return null;
        }

        String text = extractText(update);

        if (text == null || text.isBlank()) {
            return null;
        }

        if (isCommand(text)) {
            String command = extractCommand(text);
            meterRegistry.counter("command_requests", "command", command).increment();

            if (!BotCommands.CANCEL.equals(command) && dialogSessionRepository.existsByChatId(chatId)) {
                dialogSessionRepository.deleteByChatId(chatId);
            }

            for (TelegramCommandHandler handler : handlers) {
                if (handler.supports(command)) {
                    return handler.handle(update, channel);
                }
            }

            return unknownHandler.handle(chatId);
        }

        if (dialogSessionRepository.existsByChatId(chatId)) {
            return dialogMessageService.handle(chatId, text);
        }

        return unknownHandler.handle(chatId);
    }

    private boolean isCommand(String text) {
        return text.startsWith(COMMAND_PREFIX);
    }

    private String extractCommand(String text) {
        return text.trim().split(COMMAND_SEPARATOR_REGEX)[COMMAND_INDEX];
    }

    private String extractText(Update update) {
        if (update.message() != null) {
            return update.message().text();
        }

        if (update.editedMessage() != null) {
            return update.editedMessage().text();
        }

        return null;
    }

    private Long extractChatId(Update update) {
        if (update.message() != null && update.message().chat() != null) {
            return update.message().chat().id();
        }

        if (update.editedMessage() != null && update.editedMessage().chat() != null) {
            return update.editedMessage().chat().id();
        }

        return null;
    }
}
