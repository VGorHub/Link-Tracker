package backend.academy.linktracker.scrapper.model;

import java.util.List;

public record TrackedLink(long id, String url, List<String> tags) {

    public TrackedLink {
        tags = tags == null ? List.of() : List.copyOf(tags);
    }
}
