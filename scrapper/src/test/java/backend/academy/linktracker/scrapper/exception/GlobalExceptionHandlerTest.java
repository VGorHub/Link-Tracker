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
    void shouldMapChatAlreadyRegisteredToConflict() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleChatAlreadyRegistered(new ChatAlreadyRegisteredException(1L));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("409", response.getBody().getCode());
    }

    @Test
    void shouldMapLinkAlreadyExistsToConflict() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleLinkAlreadyExists(new LinkAlreadyExistsException("https://github.com/owner/repo"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void shouldMapLinkNotFoundToNotFound() {
        ResponseEntity<ApiErrorResponse> response = handler.handleLinkNotFound(new LinkNotFoundException(1L));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldMapExternalClientToBadGateway() {
        ResponseEntity<ApiErrorResponse> response =
                handler.handleExternalClient(new ExternalClientException("GitHub недоступен"));

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
    }

    @Test
    void shouldMapBotClientToBadGateway() {
        ResponseEntity<ApiErrorResponse> response = handler.handleBotClient(new BotClientException("bot недоступен"));

        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
    }

    @Test
    void shouldMapConstraintViolationToBadRequest() {
        ResponseEntity<ApiErrorResponse> response = handler.handleConstraintViolation(
                new jakarta.validation.ConstraintViolationException("invalid", java.util.Set.of()));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldMapUnexpectedExceptionToInternalServerError() {
        ResponseEntity<ApiErrorResponse> response = handler.handleUnexpected(new RuntimeException("boom"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("500", response.getBody().getCode());
        assertEquals("Внутренняя ошибка сервиса.", response.getBody().getMessage());
    }
}
