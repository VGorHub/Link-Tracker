package backend.academy.linktracker.bot.commands;

import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.editedMessageUpdate;
import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.withoutChatUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.commands.handler.TelegramCommandHandler;
import backend.academy.linktracker.bot.commands.handler.UnknownCommandHandler;
import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import backend.academy.linktracker.bot.service.DialogMessageService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommandDispatcherTest {

    @Mock
    private TelegramCommandHandler handler;

    @Mock
    private UnknownCommandHandler unknownHandler;

    @Mock
    private DialogSessionRepository dialogSessionRepository;

    @Mock
    private DialogMessageService dialogMessageService;

    @Test
    void shouldReturnNullWhenUpdateHasNoChat() {
        CommandDispatcher dispatcher = new CommandDispatcher(
                List.of(handler),
                unknownHandler,
                dialogSessionRepository,
                dialogMessageService,
                new SimpleMeterRegistry());

        SendMessage result = dispatcher.dispatch(withoutChatUpdate());

        assertNull(result);
    }

    @Test
    void shouldCancelActiveTrackDialogWhenAnotherCommandArrives() {
        Update update = messageUpdate(1L, "/start extra");
        SendMessage expected = new SendMessage(1L, "ok");
        when(dialogSessionRepository.existsByChatId(1L)).thenReturn(true);
        when(handler.supports("/start")).thenReturn(true);
        when(handler.handle(update, ChatChannel.TELEGRAM)).thenReturn(expected);
        CommandDispatcher dispatcher = new CommandDispatcher(
                List.of(handler),
                unknownHandler,
                dialogSessionRepository,
                dialogMessageService,
                new SimpleMeterRegistry());

        SendMessage result = dispatcher.dispatch(update);

        assertEquals(expected, result);
        verify(dialogSessionRepository).deleteByChatId(1L);
        verify(handler).handle(update, ChatChannel.TELEGRAM);
    }

    @Test
    void shouldKeepDialogForCancelCommand() {
        Update update = messageUpdate(1L, "/cancel");
        SendMessage expected = new SendMessage(1L, "cancel");
        when(handler.supports("/cancel")).thenReturn(true);
        when(handler.handle(update, ChatChannel.TELEGRAM)).thenReturn(expected);
        CommandDispatcher dispatcher = new CommandDispatcher(
                List.of(handler),
                unknownHandler,
                dialogSessionRepository,
                dialogMessageService,
                new SimpleMeterRegistry());

        SendMessage result = dispatcher.dispatch(update);

        assertEquals(expected, result);
        verify(dialogSessionRepository, never()).deleteByChatId(anyLong());
    }

    @Test
    void shouldRouteDialogMessageWhenDialogExists() {
        when(dialogSessionRepository.existsByChatId(1L)).thenReturn(true);
        when(dialogMessageService.handle(1L, "hello")).thenReturn(new SendMessage(1L, "reply"));
        CommandDispatcher dispatcher = new CommandDispatcher(
                List.of(handler),
                unknownHandler,
                dialogSessionRepository,
                dialogMessageService,
                new SimpleMeterRegistry());

        SendMessage result = dispatcher.dispatch(editedMessageUpdate(1L, "hello"));

        assertEquals("reply", result.getText());
        verify(dialogMessageService).handle(1L, "hello");
    }

    @Test
    void shouldReturnUnknownHandlerForUnknownCommand() {
        when(dialogSessionRepository.existsByChatId(1L)).thenReturn(false);
        when(handler.supports("/missing")).thenReturn(false);
        when(unknownHandler.handle(1L)).thenReturn(new SendMessage(1L, "unknown"));
        CommandDispatcher dispatcher = new CommandDispatcher(
                List.of(handler),
                unknownHandler,
                dialogSessionRepository,
                dialogMessageService,
                new SimpleMeterRegistry());

        SendMessage result = dispatcher.dispatch(messageUpdate(1L, "/missing"));

        assertEquals("unknown", result.getText());
        verify(unknownHandler).handle(1L);
    }
}
