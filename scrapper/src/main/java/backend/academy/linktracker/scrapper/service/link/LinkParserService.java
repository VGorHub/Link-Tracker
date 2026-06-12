package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.api.dto.LinkSourceInfo;
import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LinkParserService {

    private final List<LinkHandler> handlers;

    public LinkParserService(List<LinkHandler> handlers) {
        this.handlers = handlers;
    }

    public LinkSource detectSource(String url) {
        return findHandler(url).source();
    }

    public List<LinkSourceInfo> describeSources() {
        return handlers.stream()
                .map(handler -> new LinkSourceInfo(handler.displayName(), handler.description(), handler.exampleUrl()))
                .toList();
    }

    public ParsedLink parse(String url) {
        return findHandler(url).parse(url);
    }

    private LinkHandler findHandler(String url) {
        URI uri = URI.create(url);

        return handlers.stream()
                .filter(handler -> handler.supports(uri))
                .findFirst()
                .orElseThrow(() -> new UnsupportedLinkException(url));
    }
}
