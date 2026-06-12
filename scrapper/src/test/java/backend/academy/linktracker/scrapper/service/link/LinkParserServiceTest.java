package backend.academy.linktracker.scrapper.service.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkSourceInfo;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkParserServiceTest {

    @Mock
    private LinkHandler handler;

    @Test
    void shouldDetectSourceUsingSupportingHandler() {
        when(handler.supports(URI.create("https://github.com/test-owner/test-repo")))
                .thenReturn(true);
        when(handler.source()).thenReturn(LinkSource.GITHUB);
        LinkParserService service = new LinkParserService(List.of(handler));

        LinkSource source = service.detectSource("https://github.com/test-owner/test-repo");

        assertEquals(LinkSource.GITHUB, source);
    }

    @Test
    void shouldParseUsingSupportingHandler() {
        GithubParsedLink parsedLink = new GithubParsedLink("test-owner", "test-repo");
        when(handler.supports(URI.create("https://github.com/test-owner/test-repo")))
                .thenReturn(true);
        when(handler.parse("https://github.com/test-owner/test-repo")).thenReturn(parsedLink);
        LinkParserService service = new LinkParserService(List.of(handler));

        ParsedLink result = service.parse("https://github.com/test-owner/test-repo");

        assertEquals(parsedLink, result);
    }

    @Test
    void shouldThrowWhenNoHandlerSupportsUrl() {
        when(handler.supports(URI.create("https://example.com"))).thenReturn(false);
        LinkParserService service = new LinkParserService(List.of(handler));

        assertThrows(UnsupportedLinkException.class, () -> service.parse("https://example.com"));
    }

    @Test
    void shouldDescribeSourcesFromHandlers() {
        when(handler.displayName()).thenReturn("GitHub");
        when(handler.description()).thenReturn("репозитории");
        when(handler.exampleUrl()).thenReturn("https://github.com/owner/repo");
        LinkParserService service = new LinkParserService(List.of(handler));

        List<LinkSourceInfo> sources = service.describeSources();

        assertEquals(1, sources.size());
        assertEquals("GitHub", sources.getFirst().getName());
        assertEquals("репозитории", sources.getFirst().getDescription());
        assertEquals("https://github.com/owner/repo", sources.getFirst().getExample());
    }
}
