package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;

public record StackoverflowParsedLink(long questionId) implements ParsedLink {

    @Override
    public LinkSource source() {
        return LinkSource.STACKOVERFLOW;
    }
}
