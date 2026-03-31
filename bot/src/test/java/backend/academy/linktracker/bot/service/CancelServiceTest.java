package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.CANCEL_RESPONSE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import backend.academy.linktracker.bot.model.DialogSession;
import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.InMemoryDialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;

class CancelServiceTest {

    @Test
    void shouldCancelActiveDialog() {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        repository.save(new DialogSession(1L, DialogState.WAITING_TRACK_LINK, null));
        CancelService service = new CancelService(repository);

        SendMessage result = service.cancel(1L);

        assertEquals(CANCEL_RESPONSE, result.getText());
        assertFalse(repository.existsByChatId(1L));
    }
}
