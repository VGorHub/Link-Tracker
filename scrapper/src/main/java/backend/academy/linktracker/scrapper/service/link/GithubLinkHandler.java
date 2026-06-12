package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class GithubLinkHandler implements LinkHandler {

    private static final Set<String> SUPPORTED_HOSTS = Set.of("github.com", "www.github.com");

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        return host != null && SUPPORTED_HOSTS.contains(host.toLowerCase());
    }

    @Override
    public LinkSource source() {
        return LinkSource.GITHUB;
    }

    @Override
    public ParsedLink parse(String url) {
        URI uri = URI.create(url);

        if (!supports(uri)) {
            throw new UnsupportedLinkException(url);
        }

        List<String> segments = extractPathSegments(uri);
        if (segments.size() < 2) {
            throw new UnsupportedLinkException(url);
        }

        return new GithubParsedLink(segments.get(0), segments.get(1));
    }

    @Override
    public String displayName() {
        return "GitHub";
    }

    @Override
    public String description() {
        return "отслеживание репозиториев: новые issues и pull requests";
    }

    @Override
    public String exampleUrl() {
        return "https://github.com/owner/repo";
    }

    private List<String> extractPathSegments(URI uri) {
        String path = uri.getPath();
        if (path == null || path.isBlank()) {
            return List.of();
        }

        return Arrays.stream(path.split("/"))
                .filter(segment -> !segment.isBlank())
                .toList();
    }
}
