package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.GithubClient;
import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.service.link.LinkMetadata;
import backend.academy.linktracker.scrapper.service.link.LinkParserService;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkCheckerService {

    private final LinkParserService linkParserService;
    private final GithubClient githubClient;
    private final StackoverflowClient stackoverflowClient;

    public TrackedLink prepareNewTrackedLink(long id, String url, List<String> tags) {
        LinkSource source = linkParserService.detectSource(url);
        return new TrackedLink(id, url, tags, source, null, null);
    }

    public LinkCheckResult check(TrackedLink trackedLink) {
        LinkMetadata metadata = linkParserService.parse(trackedLink.getUrl());

        return switch (metadata.source()) {
            case GITHUB -> checkGithub(trackedLink, metadata);
            case STACKOVERFLOW -> checkStackoverflow(trackedLink, metadata);
        };
    }

    private LinkCheckResult checkGithub(TrackedLink trackedLink, LinkMetadata metadata) {
        GithubRepositoryResponse response = githubClient.getRepository(metadata.githubCoordinates());

        String snapshot = response.updatedAt();
        boolean updated = isUpdated(trackedLink.getLastSnapshot(), snapshot);

        String description = updated
                ? "GitHub repository updated at " + response.updatedAt()
                : "Изменений в GitHub repository не найдено.";

        return new LinkCheckResult(snapshot, description, updated);
    }

    private LinkCheckResult checkStackoverflow(TrackedLink trackedLink, LinkMetadata metadata) {
        StackoverflowQuestionItemResponse response =
                stackoverflowClient.getQuestion(metadata.stackoverflowQuestionId());

        String snapshot = String.valueOf(response.lastActivityDate());
        boolean updated = isUpdated(trackedLink.getLastSnapshot(), snapshot);

        String description = updated
                ? "StackOverflow question has new activity at " + Instant.ofEpochSecond(response.lastActivityDate())
                : "Изменений в StackOverflow question не найдено.";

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
