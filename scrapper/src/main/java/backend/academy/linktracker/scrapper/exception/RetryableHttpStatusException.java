package backend.academy.linktracker.scrapper.exception;

public class RetryableHttpStatusException extends BotClientException {

    public RetryableHttpStatusException(String message) {
        super(message);
    }

    public RetryableHttpStatusException(String message, Throwable cause) {
        super(message, cause);
    }
}
