package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class StackoverflowLinkHandler implements LinkHandler {

    private static final Set<String> SUPPORTED_HOSTS = Set.of("stackoverflow.com", "www.stackoverflow.com");

    private static final String QUESTIONS_SEGMENT = "questions";

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        return host != null && SUPPORTED_HOSTS.contains(host.toLowerCase());
    }

    @Override
    public LinkSource source() {
        return LinkSource.STACKOVERFLOW;
    }

    @Override
    public ParsedLink parse(String url) {
        URI uri = URI.create(url);

        if (!supports(uri)) {
            throw new UnsupportedLinkException(url);
        }

        List<String> segments = pathSegments(uri);

        if (segments.size() < 2 || !QUESTIONS_SEGMENT.equals(segments.get(0))) {
            throw new UnsupportedLinkException(url);
        }

        try {
            long questionId = Long.parseLong(segments.get(1));
            return new StackoverflowParsedLink(questionId);
        } catch (NumberFormatException _) {
            throw new UnsupportedLinkException(url);
        }
    }

    @Override
    public String displayName() {
        return "StackOverflow";
    }

    @Override
    public String description() {
        return "отслеживание вопросов: новые ответы и комментарии";
    }

    @Override
    public String exampleUrl() {
        return "https://stackoverflow.com/questions/12345678";
    }

    private List<String> pathSegments(URI uri) {
        String path = uri.getPath();

        if (path == null || path.isBlank()) {
            return List.of();
        }

        return Arrays.stream(path.split("/"))
                .filter(segment -> !segment.isBlank())
                .toList();
    }
}
