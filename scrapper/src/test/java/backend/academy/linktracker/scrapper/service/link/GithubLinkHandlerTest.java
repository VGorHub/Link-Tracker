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
        assertTrue(handler.supports(URI.create("https://github.com/test-owner/test-repo")));
        assertTrue(handler.supports(URI.create("https://www.github.com/test-owner/test-repo")));
        assertFalse(handler.supports(URI.create("https://gitlab.com/test-owner/test-repo")));
    }

    @Test
    void shouldParseOwnerAndRepository() {
        GithubParsedLink result = (GithubParsedLink) handler.parse("https://github.com/test-owner/test-repo/issues");

        assertEquals("test-owner", result.owner());
        assertEquals("test-repo", result.repository());
    }

    @Test
    void shouldThrowForInvalidGithubUrl() {
        assertThrows(UnsupportedLinkException.class, () -> handler.parse("https://github.com/test-owner"));
    }

    @Test
    void shouldDescribeSource() {
        assertEquals("GitHub", handler.displayName());
        assertFalse(handler.description().isBlank());
        assertTrue(handler.exampleUrl().startsWith("https://github.com"));
    }
}
