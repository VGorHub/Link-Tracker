package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.model.DialogSession;
import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TrackService {

    public static final String TRACK_LINK_REQUEST = "Отправьте ссылку для отслеживания.";
    private final DialogSessionRepository dialogSessionRepository;

    public SendMessage startTracking(long chatId) {
        DialogSession session = new DialogSession(chatId, DialogState.WAITING_TRACK_LINK, null);
        dialogSessionRepository.save(session);

        return new SendMessage(chatId, TRACK_LINK_REQUEST);
    }
}
