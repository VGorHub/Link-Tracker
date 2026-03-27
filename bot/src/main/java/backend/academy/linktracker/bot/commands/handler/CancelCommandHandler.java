package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.service.CancelService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CancelCommandHandler implements TelegramCommandHandler {

    public static final String CANCEL_DESCRIPTION = "Отменить текущее действие";

    private final CancelService cancelService;

    @Override
    public String command() {
        return BotCommands.CANCEL;
    }

    @Override
    public String description() {
        return CANCEL_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return cancelService.cancel(chatId);
    }
}
