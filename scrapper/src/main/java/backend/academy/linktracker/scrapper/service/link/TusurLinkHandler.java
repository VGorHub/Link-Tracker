package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.exception.UnsupportedLinkException;
import backend.academy.linktracker.scrapper.model.LinkSource;
import java.net.URI;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class TusurLinkHandler implements LinkHandler {

    private static final Set<String> SUPPORTED_HOSTS = Set.of("tusur.ru", "www.tusur.ru");

    private static final String ROOT_PATH = "/";

    @Override
    public boolean supports(URI uri) {
        String host = uri.getHost();
        return host != null && SUPPORTED_HOSTS.contains(host.toLowerCase());
    }

    @Override
    public LinkSource source() {
        return LinkSource.TUSUR;
    }

    @Override
    public ParsedLink parse(String url) {
        URI uri = URI.create(url);

        if (!supports(uri)) {
            throw new UnsupportedLinkException(url);
        }

        String path = uri.getPath();
        if (path == null || path.isBlank()) {
            path = ROOT_PATH;
        }

        return new TusurParsedLink(path);
    }

    @Override
    public String displayName() {
        return "ТУСУР";
    }

    @Override
    public String description() {
        return "отслеживание страниц tusur.ru: новые публикации и изменения содержимого";
    }

    @Override
    public String exampleUrl() {
        return "https://tusur.ru/ru/novosti-i-meropriyatiya/novosti";
    }
}
