package backend.academy.linktracker.scrapper.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.exception.NonRetryableHttpStatusException;
import backend.academy.linktracker.scrapper.exception.RetryableHttpStatusException;
import backend.academy.linktracker.scrapper.properties.HttpRetryProperties;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

class BotClientTest {

    private MockRestServiceServer server;
    private BotClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new BotClient(builder.build(), httpRetryProperties());
    }

    @Test
    void shouldSendUpdate() {
        server.expect(requestTo("http://localhost/updates"))
                .andExpect(method(POST))
                .andExpect(
                        content()
                                .json(
                                        "{\"id\":1,\"url\":\"https://github.com/test-owner/test-repo\",\"description\":\"updated\",\"tgChatIds\":[1,2]}"))
                .andRespond(withNoContent());

        client.sendUpdate(
                new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L, 2L)));

        server.verify();
    }

    @Test
    void shouldThrowRetryableExceptionOnRetryableStatus() {
        server.expect(requestTo("http://localhost/updates"))
                .andExpect(method(POST))
                .andRespond(withServerError().contentType(MediaType.APPLICATION_JSON));
        LinkUpdateRequest request =
                new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));

        RetryableHttpStatusException exception =
                assertThrows(RetryableHttpStatusException.class, () -> client.sendUpdate(request));

        assertEquals("Ошибка при отправке обновления в bot. HTTP status: 500", exception.getMessage());
    }

    @Test
    void shouldThrowNonRetryableExceptionOnNonRetryableStatus() {
        server.expect(requestTo("http://localhost/updates"))
                .andExpect(method(POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).contentType(MediaType.APPLICATION_JSON));
        LinkUpdateRequest request =
                new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));

        NonRetryableHttpStatusException exception =
                assertThrows(NonRetryableHttpStatusException.class, () -> client.sendUpdate(request));

        assertEquals("Ошибка при отправке обновления в bot. HTTP status: 400", exception.getMessage());
    }

    @Test
    void shouldThrowRetryableExceptionOnTransportError() {
        server.expect(requestTo("http://localhost/updates"))
                .andExpect(method(POST))
                .andRespond(withException(new IOException("Connection reset")));
        LinkUpdateRequest request =
                new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));

        RetryableHttpStatusException exception =
                assertThrows(RetryableHttpStatusException.class, () -> client.sendUpdate(request));

        assertEquals("Ошибка при отправке обновления в bot", exception.getMessage());
        assertInstanceOf(ResourceAccessException.class, exception.getCause());
    }

    private static HttpRetryProperties httpRetryProperties() {
        HttpRetryProperties properties = new HttpRetryProperties();
        properties.setRetryableStatuses(Set.of(500, 502, 503, 504));
        return properties;
    }
}
