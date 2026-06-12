package backend.academy.linktracker.scrapper.service.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import java.net.URI;
import org.junit.jupiter.api.Test;

class TusurLinkHandlerTest {

    private final TusurLinkHandler handler = new TusurLinkHandler();

    @Test
    void shouldSupportTusurHosts() {
        assertTrue(handler.supports(URI.create("https://tusur.ru")));
        assertTrue(handler.supports(URI.create("https://www.tusur.ru/ru/novosti-i-meropriyatiya")));
        assertFalse(handler.supports(URI.create("https://tpu.ru")));
        assertFalse(handler.supports(URI.create("https://github.com/test-owner/test-repo")));
    }

    @Test
    void shouldParsePath() {
        TusurParsedLink result = (TusurParsedLink) handler.parse("https://tusur.ru/ru/novosti-i-meropriyatiya/novosti");

        assertEquals("/ru/novosti-i-meropriyatiya/novosti", result.path());
    }

    @Test
    void shouldParseRootPathForBareHost() {
        TusurParsedLink result = (TusurParsedLink) handler.parse("https://tusur.ru");

        assertEquals("/", result.path());
    }

    @Test
    void shouldThrowForUnsupportedHost() {
        assertThrows(UnsupportedLinkException.class, () -> handler.parse("https://tpu.ru/news"));
    }

    @Test
    void shouldDescribeSource() {
        assertEquals("ТУСУР", handler.displayName());
        assertFalse(handler.description().isBlank());
        assertTrue(handler.exampleUrl().startsWith("https://tusur.ru"));
    }
}
