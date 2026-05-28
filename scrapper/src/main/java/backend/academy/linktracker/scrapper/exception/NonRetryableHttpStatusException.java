package backend.academy.linktracker.scrapper.exception;

public class NonRetryableHttpStatusException extends BotClientException {

    public NonRetryableHttpStatusException(String message) {
        super(message);
    }

    public NonRetryableHttpStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}
