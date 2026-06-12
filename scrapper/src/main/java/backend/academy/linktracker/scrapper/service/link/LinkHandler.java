package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;

public interface LinkHandler {
    boolean supports(URI uri);

    LinkSource source();

    ParsedLink parse(String url);

    String displayName();

    String description();

    String exampleUrl();
}
