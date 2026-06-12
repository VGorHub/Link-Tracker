package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;

public record TusurParsedLink(String path) implements ParsedLink {

    @Override
    public LinkSource source() {
        return LinkSource.TUSUR;
    }
}
