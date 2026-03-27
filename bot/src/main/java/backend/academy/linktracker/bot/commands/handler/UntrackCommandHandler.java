package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.service.UntrackService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackCommandHandler implements TelegramCommandHandler {

    public static final String UNTRACK_DESCRIPTION = "Прекратить отслеживание ссылки";

    private final UntrackService untrackService;

    @Override
    public String command() {
        return BotCommands.UNTRACK;
    }

    @Override
    public String description() {
        return UNTRACK_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return untrackService.startUntracking(chatId);
    }
}
