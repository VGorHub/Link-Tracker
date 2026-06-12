package backend.academy.linktracker.scrapper.service.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import java.net.URI;
import org.junit.jupiter.api.Test;

class StackoverflowLinkHandlerTest {

    private final StackoverflowLinkHandler handler = new StackoverflowLinkHandler();

    @Test
    void shouldSupportStackoverflowHosts() {
        assertTrue(handler.supports(URI.create("https://stackoverflow.com/questions/1/test")));
        assertTrue(handler.supports(URI.create("https://www.stackoverflow.com/questions/1/test")));
        assertFalse(handler.supports(URI.create("https://superuser.com/questions/1/test")));
    }

    @Test
    void shouldParseQuestionId() {
        StackoverflowParsedLink result =
                (StackoverflowParsedLink) handler.parse("https://stackoverflow.com/questions/12345/title");

        assertEquals(12345L, result.questionId());
    }

    @Test
    void shouldThrowForInvalidQuestionId() {
        assertThrows(
                UnsupportedLinkException.class,
                () -> handler.parse("https://stackoverflow.com/questions/not-a-number"));
    }

    @Test
    void shouldDescribeSource() {
        assertEquals("StackOverflow", handler.displayName());
        assertFalse(handler.description().isBlank());
        assertTrue(handler.exampleUrl().startsWith("https://stackoverflow.com"));
    }
}
