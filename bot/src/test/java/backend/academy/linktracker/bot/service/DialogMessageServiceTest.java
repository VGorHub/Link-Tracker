package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.INVALID_LINK_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_TRACKED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.NO_ACTIVE_DIALOG_FALLBACK_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.TRACK_TAGS_REQUEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.model.DialogSession;
import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.InMemoryDialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DialogMessageServiceTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Test
    void shouldReturnFallbackWhenNoActiveDialog() {
        DialogMessageService service = new DialogMessageService(new InMemoryDialogSessionRepository(), scrapperClient);

        SendMessage result = service.handle(1L, "anything");

        assertEquals(NO_ACTIVE_DIALOG_FALLBACK_RESPONSE, result.getText());
        verifyNoInteractions(scrapperClient);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "ftp://example.com/file", "https://", "github.com/test-owner/test-repo"})
    void shouldRejectInvalidTrackLink(String invalidLink) {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        repository.save(new DialogSession(1L, DialogState.WAITING_TRACK_LINK, null));
        DialogMessageService service = new DialogMessageService(repository, scrapperClient);

        SendMessage result = service.handle(1L, invalidLink);

        assertEquals(INVALID_LINK_RESPONSE, result.getText());
        verifyNoInteractions(scrapperClient);
    }

    @Test
    void shouldMoveToTagsStepForValidTrackLink() {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        repository.save(new DialogSession(1L, DialogState.WAITING_TRACK_LINK, null));
        DialogMessageService service = new DialogMessageService(repository, scrapperClient);

        SendMessage result = service.handle(1L, "https://github.com/test-owner/test-repo");

        assertEquals(TRACK_TAGS_REQUEST, result.getText());
        DialogSession session = repository.findByChatId(1L).orElseThrow();
        assertEquals(DialogState.WAITING_TRACK_TAGS, session.getState());
        assertEquals("https://github.com/test-owner/test-repo", session.getPendingLink());
        verifyNoInteractions(scrapperClient);
    }

    @Test
    void shouldTrackLinkWithParsedTagsAndDeleteSession() {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        repository.save(new DialogSession(1L, DialogState.WAITING_TRACK_TAGS, "https://github.com/test-owner/test-repo"));
        DialogMessageService service = new DialogMessageService(repository, scrapperClient);
        when(scrapperClient.addLink(eq(1L), any(AddLinkRequest.class)))
                .thenAnswer(invocation -> {
                    AddLinkRequest request = invocation.getArgument(1);
                    return new LinkResponse(1L, request.getLink()).tags(request.getTags());
                });

        SendMessage result = service.handle(1L, " java, sdk , java ,  ");

        ArgumentCaptor<AddLinkRequest> requestCaptor = ArgumentCaptor.forClass(AddLinkRequest.class);
        verify(scrapperClient).addLink(eq(1L), requestCaptor.capture());
        assertEquals(LINK_TRACKED_RESPONSE, result.getText());
        assertFalse(repository.existsByChatId(1L));
        assertEquals("https://github.com/test-owner/test-repo", requestCaptor.getValue().getLink());
        assertEquals(List.of("java", "sdk"), requestCaptor.getValue().getTags());
    }

    @Test
    void shouldTrackLinkWithoutTagsWhenInputIsEmpty() {
        InMemoryDialogSessionRepository repository = new InMemoryDialogSessionRepository();
        repository.save(new DialogSession(1L, DialogState.WAITING_TRACK_TAGS, "https://github.com/test-owner/test-repo"));
        DialogMessageService service = new DialogMessageService(repository, scrapperClient);
        when(scrapperClient.addLink(eq(1L), any(AddLinkRequest.class)))
                .thenAnswer(invocation -> {
                    AddLinkRequest request = invocation.getArgument(1);
                    return new LinkResponse(1L, request.getLink()).tags(request.getTags());
                });

        SendMessage result = service.handle(1L, "   ");

        ArgumentCaptor<AddLinkRequest> requestCaptor = ArgumentCaptor.forClass(AddLinkRequest.class);
        verify(scrapperClient).addLink(eq(1L), requestCaptor.capture());
        assertEquals(LINK_TRACKED_RESPONSE, result.getText());
        assertFalse(repository.existsByChatId(1L));
        assertEquals(List.of(), requestCaptor.getValue().getTags());
    }
}
