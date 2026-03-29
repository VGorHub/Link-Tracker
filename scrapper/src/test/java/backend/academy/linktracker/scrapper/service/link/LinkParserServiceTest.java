package backend.academy.linktracker.scrapper.service.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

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
        when(handler.supports(URI.create("https://github.com/openai/openai-java"))).thenReturn(true);
        when(handler.source()).thenReturn(LinkSource.GITHUB);
        LinkParserService service = new LinkParserService(List.of(handler));

        LinkSource source = service.detectSource("https://github.com/openai/openai-java");

        assertEquals(LinkSource.GITHUB, source);
    }

    @Test
    void shouldParseUsingSupportingHandler() {
        GithubParsedLink parsedLink = new GithubParsedLink("openai", "openai-java");
        when(handler.supports(URI.create("https://github.com/openai/openai-java"))).thenReturn(true);
        when(handler.parse("https://github.com/openai/openai-java")).thenReturn(parsedLink);
        LinkParserService service = new LinkParserService(List.of(handler));

        ParsedLink result = service.parse("https://github.com/openai/openai-java");

        assertEquals(parsedLink, result);
    }

    @Test
    void shouldThrowWhenNoHandlerSupportsUrl() {
        when(handler.supports(URI.create("https://example.com"))).thenReturn(false);
        LinkParserService service = new LinkParserService(List.of(handler));

        assertThrows(UnsupportedLinkException.class, () -> service.parse("https://example.com"));
    }
}
