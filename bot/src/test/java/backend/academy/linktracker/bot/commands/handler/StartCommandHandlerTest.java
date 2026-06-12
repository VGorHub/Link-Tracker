package backend.academy.linktracker.bot.commands.handler;

import static backend.academy.linktracker.bot.messages.BotMessages.ALREADY_REGISTERED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.START_RESPONSE;
import static backend.academy.linktracker.bot.support.TelegramUpdateFactory.messageUpdate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StartCommandHandlerTest {

    @Mock
    private ScrapperClient scrapperClient;

    @Test
    void shouldRegisterChatAndReturnStartMessage() {
        StartCommandHandler handler = new StartCommandHandler(scrapperClient);
        doNothing().when(scrapperClient).registerChat(1L, ChatChannel.TELEGRAM);

        var result = handler.handle(messageUpdate(1L, "/start"));

        assertEquals(START_RESPONSE, result.getText());
        verify(scrapperClient).registerChat(1L, ChatChannel.TELEGRAM);
    }

    @Test
    void shouldRegisterChatWithMaxChannel() {
        StartCommandHandler handler = new StartCommandHandler(scrapperClient);
        doNothing().when(scrapperClient).registerChat(1L, ChatChannel.MAX);

        var result = handler.handle(messageUpdate(1L, "/start"), ChatChannel.MAX);

        assertEquals(START_RESPONSE, result.getText());
        verify(scrapperClient).registerChat(1L, ChatChannel.MAX);
    }

    @Test
    void shouldReturnAlreadyRegisteredMessageForConflict() {
        StartCommandHandler handler = new StartCommandHandler(scrapperClient);
        doThrow(new ScrapperClientException(409, "exists")).when(scrapperClient).registerChat(1L, ChatChannel.TELEGRAM);

        var result = handler.handle(messageUpdate(1L, "/start"));

        assertEquals(ALREADY_REGISTERED_RESPONSE, result.getText());
    }

    @Test
    void shouldReturnFallbackMessageForUnexpectedScrapperError() {
        StartCommandHandler handler = new StartCommandHandler(scrapperClient);
        doThrow(new ScrapperClientException(500, "boom")).when(scrapperClient).registerChat(1L, ChatChannel.TELEGRAM);

        var result = handler.handle(messageUpdate(1L, "/start"));

        assertEquals("Не удалось зарегистрировать чат. Попробуйте позже.", result.getText());
    }
}
