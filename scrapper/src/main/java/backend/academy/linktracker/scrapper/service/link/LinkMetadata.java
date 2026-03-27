package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;

public record LinkMetadata(LinkSource source, GithubCoordinates githubCoordinates, Long stackoverflowQuestionId) {
    public static LinkMetadata github(String owner, String repository) {
        return new LinkMetadata(LinkSource.GITHUB, new GithubCoordinates(owner, repository), null);
    }

    public static LinkMetadata stackoverflow(long questionId) {
        return new LinkMetadata(LinkSource.STACKOVERFLOW, null, questionId);
    }

    public record GithubCoordinates(String owner, String repository) {}
}
