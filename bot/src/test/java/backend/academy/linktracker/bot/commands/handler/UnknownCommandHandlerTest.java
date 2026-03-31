package backend.academy.linktracker.bot.commands.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UnknownCommandHandlerTest {

    @Test
    void shouldReturnUnknownCommandMessage() {
        UnknownCommandHandler handler = new UnknownCommandHandler();

        var result = handler.handle(1L);

        assertEquals(1L, result.getChatId());
        assertEquals("Неизвестная команда. Используйте /help.", result.getText());
    }
}
