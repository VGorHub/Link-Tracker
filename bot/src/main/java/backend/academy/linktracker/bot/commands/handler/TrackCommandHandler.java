package backend.academy.linktracker.bot.commands.handler;

import backend.academy.linktracker.bot.commands.BotCommands;
import backend.academy.linktracker.bot.service.TrackService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackCommandHandler implements TelegramCommandHandler {

    public static final String TRACK_DESCRIPTION = "Начать отслеживание ссылки";

    private final TrackService trackService;

    @Override
    public String command() {
        return BotCommands.TRACK;
    }

    @Override
    public String description() {
        return TRACK_DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return trackService.startTracking(chatId);
    }
}
