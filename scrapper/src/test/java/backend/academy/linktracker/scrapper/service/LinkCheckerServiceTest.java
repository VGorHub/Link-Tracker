package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.checker.LinkSourceChecker;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import backend.academy.linktracker.scrapper.service.link.LinkParserService;
import backend.academy.linktracker.scrapper.service.link.StackoverflowParsedLink;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkCheckerServiceTest {

    @Mock
    private LinkParserService linkParserService;

    @Mock
    private LinkSourceChecker githubChecker;

    @Test
    void shouldPrepareNewLinkWithDetectedSource() {
        when(linkParserService.detectSource("https://github.com/test-owner/test-repo"))
                .thenReturn(LinkSource.GITHUB);
        LinkCheckerService service = new LinkCheckerService(linkParserService, List.of());

        Link link = service.prepareNewLink("https://github.com/test-owner/test-repo");

        assertEquals(0L, link.getId());
        assertEquals("https://github.com/test-owner/test-repo", link.getUrl());
        assertEquals(LinkSource.GITHUB, link.getSource());
    }

    @Test
    void shouldDelegateCheckToCheckerForParsedSource() {
        GithubParsedLink parsedLink = new GithubParsedLink("test-owner", "test-repo");
        Link link = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, "snapshot-1", null);
        LinkCheckResult expectedResult = new LinkCheckResult("snapshot-2", "updated", true, "Vladimir");
        when(githubChecker.source()).thenReturn(LinkSource.GITHUB);
        when(linkParserService.parse(link.getUrl())).thenReturn(parsedLink);
        when(githubChecker.check("snapshot-1", parsedLink)).thenReturn(expectedResult);
        LinkCheckerService service = new LinkCheckerService(linkParserService, List.of(githubChecker));

        LinkCheckResult result = service.check(link);

        assertEquals(expectedResult, result);
        verify(githubChecker).check("snapshot-1", parsedLink);
    }

    @Test
    void shouldThrowWhenCheckerForSourceIsMissing() {
        String url = "https://stackoverflow.com/questions/42";
        when(linkParserService.parse(url)).thenReturn(new StackoverflowParsedLink(42L));
        LinkCheckerService service = new LinkCheckerService(linkParserService, List.of());
        Link link = new Link(1L, url, LinkSource.STACKOVERFLOW, null, null);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> service.check(link));

        assertEquals("No checker registered for source: STACKOVERFLOW", exception.getMessage());
    }
}
