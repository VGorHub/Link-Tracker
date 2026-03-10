package backend.academy.linktracker.scrapper.exception;

public class UnsupportedLinkException extends RuntimeException {

    public UnsupportedLinkException(String url) {
        super("Ссылка не поддерживается: " + url);
    }
}
