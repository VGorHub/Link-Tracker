package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.UpdateDescriptionFormatter;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GithubLinkSourceChecker implements LinkSourceChecker {

    private final GithubClient githubClient;

    @Override
    public LinkSource source() {
        return LinkSource.GITHUB;
    }

    @Override
    public LinkCheckResult check(String previousSnapshot, ParsedLink parsedLink) {
        GithubParsedLink githubParsedLink = (GithubParsedLink) parsedLink;
        GithubRepositoryResponse repository = githubClient
                .getRepository(githubParsedLink)
                .orElseThrow(() -> new ExternalClientException("GitHub вернул пустой ответ."));
        GithubIssueResponse issue =
                githubClient.getLatestIssueOrPullRequest(githubParsedLink).orElse(null);
        if (issue == null) {
            return new LinkCheckResult(
                    repository.updatedAt(), "Изменений в GitHub repository не найдено.", false, null);
        }

        String snapshot = buildSnapshot(issue);
        boolean updated = isUpdated(previousSnapshot, snapshot);
        String description =
                updated ? UpdateDescriptionFormatter.formatGithub(issue) : "Изменений в GitHub repository не найдено.";
        String author = issue.user() == null ? null : issue.user().login();

        return new LinkCheckResult(snapshot, description, updated, author);
    }

    private boolean isUpdated(String previousSnapshot, String currentSnapshot) {
        if (currentSnapshot == null || currentSnapshot.isBlank()) {
            return false;
        }

        if (previousSnapshot == null || previousSnapshot.isBlank()) {
            return false;
        }

        return !previousSnapshot.equals(currentSnapshot);
    }

    private String buildSnapshot(GithubIssueResponse issue) {
        return (issue.isPullRequest() ? "pr:" : "issue:") + issue.id();
    }
}
