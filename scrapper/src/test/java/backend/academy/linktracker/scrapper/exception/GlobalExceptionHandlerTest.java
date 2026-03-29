package backend.academy.linktracker.scrapper.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.api.dto.ApiErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldMapChatNotFoundToNotFound() {
        ResponseEntity<ApiErrorResponse> response = handler.handleChatNotFound(new ChatNotFoundException(1L));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("404", response.getBody().getCode());
    }

    @Test
    void shouldMapUnsupportedLinkToBadRequest() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleUnsupportedLink(new UnsupportedLinkException("bad-link"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("400", response.getBody().getCode());
        assertEquals("Bad Request", response.getBody().getDetails());
    }

    @Test
    void shouldMapUnexpectedExceptionToInternalServerError() {
        ResponseEntity<ApiErrorResponse> response = handler.handleUnexpected(new RuntimeException("boom"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("500", response.getBody().getCode());
        assertEquals("Внутренняя ошибка сервиса.", response.getBody().getMessage());
    }
}
