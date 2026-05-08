package backend.academy.linktracker.scrapper.exception;

public class LinkNotFoundException extends RuntimeException {

    public LinkNotFoundException(String url) {
        super("Ссылка не найдена: " + url);
    }

    public LinkNotFoundException(long linkId) {
        super("Ссылка с id " + linkId + " не найдена.");
    }
}
