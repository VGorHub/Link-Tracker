package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.model.DialogSession;
import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UntrackService {

    public static final String UNTRACK_LINK_REQUEST = "Отправьте ссылку, которую нужно перестать отслеживать.";
    private final DialogSessionRepository dialogSessionRepository;

    public SendMessage startUntracking(long chatId) {
        DialogSession session = new DialogSession(chatId, DialogState.WAITING_UNTRACK_LINK, null);
        dialogSessionRepository.save(session);

        return new SendMessage(chatId, UNTRACK_LINK_REQUEST);
    }
}
