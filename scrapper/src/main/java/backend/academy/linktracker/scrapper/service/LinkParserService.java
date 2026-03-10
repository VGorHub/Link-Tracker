package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LinkParserService {

    private static final String GITHUB_HOST = "github.com";
    private static final String STACKOVERFLOW_HOST = "stackoverflow.com";

    public LinkSource detectSource(String url) {
        URI uri = URI.create(url);
        String host = normalizeHost(uri.getHost());

        if (GITHUB_HOST.equals(host)) {
            return LinkSource.GITHUB;
        }

        if (STACKOVERFLOW_HOST.equals(host)) {
            return LinkSource.STACKOVERFLOW;
        }

        throw new UnsupportedLinkException(url);
    }

    public GithubCoordinates extractGithubCoordinates(String url) {
        URI uri = URI.create(url);
        validateHost(uri, GITHUB_HOST, url);

        List<String> segments = pathSegments(uri);
        if (segments.size() < 2) {
            throw new UnsupportedLinkException(url);
        }

        return new GithubCoordinates(segments.get(0), segments.get(1));
    }

    public long extractStackoverflowQuestionId(String url) {
        URI uri = URI.create(url);
        validateHost(uri, STACKOVERFLOW_HOST, url);

        List<String> segments = pathSegments(uri);
        if (segments.size() < 2 || !"questions".equals(segments.get(0))) {
            throw new UnsupportedLinkException(url);
        }

        try {
            return Long.parseLong(segments.get(1));
        } catch (NumberFormatException _) {
            throw new UnsupportedLinkException(url);
        }
    }

    private void validateHost(URI uri, String expectedHost, String url) {
        String host = normalizeHost(uri.getHost());
        if (!expectedHost.equals(host)) {
            throw new UnsupportedLinkException(url);
        }
    }

    private List<String> pathSegments(URI uri) {
        if (uri.getPath() == null || uri.getPath().isBlank()) {
            return List.of();
        }

        return List.of(uri.getPath().split("/")).stream()
                .filter(segment -> !segment.isBlank())
                .toList();
    }

    private String normalizeHost(String host) {
        if (host == null) {
            return "";
        }

        return host.startsWith("www.") ? host.substring(4) : host;
    }

    public record GithubCoordinates(String owner, String repository) {}
}
