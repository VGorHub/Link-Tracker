package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;

public record GithubParsedLink(String owner, String repository) implements ParsedLink {

    @Override
    public LinkSource source() {
        return LinkSource.GITHUB;
    }
}
