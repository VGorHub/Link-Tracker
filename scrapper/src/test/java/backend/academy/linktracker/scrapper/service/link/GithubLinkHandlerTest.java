package backend.academy.linktracker.scrapper.service.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import java.net.URI;
import org.junit.jupiter.api.Test;

class GithubLinkHandlerTest {

    private final GithubLinkHandler handler = new GithubLinkHandler();

    @Test
    void shouldSupportGithubHosts() {
        assertTrue(handler.supports(URI.create("https://github.com/openai/openai-java")));
        assertTrue(handler.supports(URI.create("https://www.github.com/openai/openai-java")));
        assertFalse(handler.supports(URI.create("https://gitlab.com/openai/openai-java")));
    }

    @Test
    void shouldParseOwnerAndRepository() {
        GithubParsedLink result = (GithubParsedLink) handler.parse("https://github.com/openai/openai-java/issues");

        assertEquals("openai", result.owner());
        assertEquals("openai-java", result.repository());
    }

    @Test
    void shouldThrowForInvalidGithubUrl() {
        assertThrows(UnsupportedLinkException.class, () -> handler.parse("https://github.com/openai"));
    }
}
