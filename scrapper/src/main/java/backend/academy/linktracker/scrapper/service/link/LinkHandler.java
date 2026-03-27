package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;

public interface LinkHandler {
    boolean supports(URI uri);

    LinkSource source();

    LinkMetadata parse(String url);
}
