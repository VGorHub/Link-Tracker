package backend.academy.linktracker.scrapper.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.link.TusurParsedLink;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class TusurClientTest {

    private MockRestServiceServer server;
    private TusurClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new TusurClient(builder.build());
    }

    @Test
    void shouldLoadPage() {
        server.expect(requestTo("http://localhost/ru/novosti-i-meropriyatiya/novosti"))
                .andExpect(method(GET))
                .andRespond(withSuccess("<html><body>news</body></html>", MediaType.TEXT_HTML));

        Optional<String> page = client.getPage(new TusurParsedLink("/ru/novosti-i-meropriyatiya/novosti"));

        assertTrue(page.isPresent());
        assertEquals("<html><body>news</body></html>", page.orElseThrow());
    }

    @Test
    void shouldThrowExternalClientExceptionOnError() {
        server.expect(requestTo("http://localhost/missing"))
                .andExpect(method(GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));
        TusurParsedLink parsedLink = new TusurParsedLink("/missing");

        ExternalClientException exception =
                assertThrows(ExternalClientException.class, () -> client.getPage(parsedLink));

        assertTrue(exception.getMessage().contains("404"));
    }
}
