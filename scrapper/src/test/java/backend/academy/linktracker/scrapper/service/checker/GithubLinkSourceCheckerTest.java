package backend.academy.linktracker.scrapper.service.checker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubUserResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GithubLinkSourceCheckerTest {

    private static final GithubParsedLink PARSED_LINK = new GithubParsedLink("owner", "repo");
    private static final GithubRepositoryResponse REPOSITORY =
            new GithubRepositoryResponse("owner/repo", "2026-01-01T00:00:00Z", "2026-01-01T00:00:00Z");

    @Mock
    private GithubClient githubClient;

    @InjectMocks
    private GithubLinkSourceChecker checker;

    @Test
    void shouldReturnSource() {
        assertEquals(LinkSource.GITHUB, checker.source());
    }

    @Test
    void shouldThrowWhenRepositoryMissing() {
        when(githubClient.getRepository(PARSED_LINK)).thenReturn(Optional.empty());

        assertThrows(ExternalClientException.class, () -> checker.check(null, PARSED_LINK));
    }

    @Test
    void shouldUseRepositoryTimestampWhenNoIssues() {
        when(githubClient.getRepository(PARSED_LINK)).thenReturn(Optional.of(REPOSITORY));
        when(githubClient.getLatestIssueOrPullRequest(PARSED_LINK)).thenReturn(Optional.empty());

        LinkCheckResult result = checker.check(null, PARSED_LINK);

        assertFalse(result.updated());
        assertEquals("2026-01-01T00:00:00Z", result.snapshot());
    }

    @Test
    void shouldDetectNewIssue() {
        GithubIssueResponse issue = new GithubIssueResponse(
                5L, "New issue", "Issue body", "2026-06-01T00:00:00Z", new GithubUserResponse("alice"), null);
        when(githubClient.getRepository(PARSED_LINK)).thenReturn(Optional.of(REPOSITORY));
        when(githubClient.getLatestIssueOrPullRequest(PARSED_LINK)).thenReturn(Optional.of(issue));

        LinkCheckResult result = checker.check("issue:1", PARSED_LINK);

        assertTrue(result.updated());
        assertEquals("issue:5", result.snapshot());
        assertEquals("alice", result.author());
        assertTrue(result.description().contains("Issue"));
    }

    @Test
    void shouldDetectNewPullRequest() {
        GithubIssueResponse pullRequest = new GithubIssueResponse(
                6L, "New PR", "PR body", "2026-06-01T00:00:00Z", new GithubUserResponse("bob"), new Object());
        when(githubClient.getRepository(PARSED_LINK)).thenReturn(Optional.of(REPOSITORY));
        when(githubClient.getLatestIssueOrPullRequest(PARSED_LINK)).thenReturn(Optional.of(pullRequest));

        LinkCheckResult result = checker.check("issue:5", PARSED_LINK);

        assertTrue(result.updated());
        assertEquals("pr:6", result.snapshot());
    }

    @Test
    void shouldNotReportUpdateOnFirstCheck() {
        GithubIssueResponse issue = new GithubIssueResponse(
                5L, "New issue", "Issue body", "2026-06-01T00:00:00Z", new GithubUserResponse("alice"), null);
        when(githubClient.getRepository(PARSED_LINK)).thenReturn(Optional.of(REPOSITORY));
        when(githubClient.getLatestIssueOrPullRequest(PARSED_LINK)).thenReturn(Optional.of(issue));

        LinkCheckResult result = checker.check(null, PARSED_LINK);

        assertFalse(result.updated());
        assertEquals("issue:5", result.snapshot());
    }
}
