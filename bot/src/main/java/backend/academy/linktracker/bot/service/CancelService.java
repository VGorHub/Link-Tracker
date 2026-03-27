package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.NO_ACTIVE_DIALOG_RESPONSE;

import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CancelService {

    public static final String CANCEL_RESPONSE = "Текущее действие отменено.";

    private final DialogSessionRepository dialogSessionRepository;

    public SendMessage cancel(long chatId) {
        if (!dialogSessionRepository.existsByChatId(chatId)) {
            return new SendMessage(chatId, NO_ACTIVE_DIALOG_RESPONSE);
        }

        dialogSessionRepository.deleteByChatId(chatId);
        return new SendMessage(chatId, CANCEL_RESPONSE);
    }
}
