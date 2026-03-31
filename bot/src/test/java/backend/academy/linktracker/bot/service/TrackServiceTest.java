package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.TRACK_LINK_REQUEST;
import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.InMemoryDialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.Test;

class TrackServiceTest {

    @Test
    void shouldStartTrackDialogAndAskForLink() {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        TrackService service = new TrackService(repository);

        SendMessage result = service.startTracking(1L);

        assertEquals(TRACK_LINK_REQUEST, result.getText());
        assertEquals(
                DialogState.WAITING_TRACK_LINK,
                repository.findByChatId(1L).orElseThrow().getState());
    }
}
