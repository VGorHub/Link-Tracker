package backend.academy.linktracker.bot.exception;

import lombok.Getter;

@Getter
public class ScrapperClientException extends RuntimeException {

    private final int statusCode;
    private final String description;

    public ScrapperClientException(int statusCode, String description) {
        super(description);
        this.statusCode = statusCode;
        this.description = description;
    }
}
