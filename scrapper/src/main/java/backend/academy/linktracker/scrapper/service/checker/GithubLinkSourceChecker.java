package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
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
        GithubRepositoryResponse response = githubClient.getRepository(githubParsedLink);

        String snapshot = response.updatedAt();
        boolean updated = isUpdated(previousSnapshot, snapshot);

        String description = updated
                ? "GitHub repository updated at " + response.updatedAt()
                : "Изменений в GitHub repository не найдено.";

        return new LinkCheckResult(snapshot, description, updated);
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
}
