package backend.academy.linktracker.bot.channel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.bot.properties.MaxProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class MaxApiClientTest {

    private MockRestServiceServer server;
    private MaxApiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder =
                RestClient.builder().baseUrl("http://localhost").defaultHeader("Authorization", "test-token");
        server = MockRestServiceServer.bindTo(builder).build();

        MaxProperties properties = new MaxProperties();
        properties.setLongPollTimeout(25);

        client = new MaxApiClient(builder.build(), properties);
    }

    @Test
    void shouldSendMessageWithAuthorizationHeader() {
        server.expect(requestTo("http://localhost/messages?chat_id=42"))
                .andExpect(method(POST))
                .andExpect(header("Authorization", "test-token"))
                .andExpect(content().json("{\"text\":\"Привет\"}"))
                .andRespond(withNoContent());

        client.sendMessage(42L, "Привет");

        server.verify();
    }

    @Test
    void shouldGetUpdatesWithoutMarker() {
        server.expect(requestTo("http://localhost/updates?timeout=25"))
                .andExpect(method(GET))
                .andExpect(header("Authorization", "test-token"))
                .andRespond(withSuccess("""
                        {"updates":[{"update_type":"message_created",
                        "message":{"recipient":{"chat_id":42},"body":{"text":"/list"}}}],"marker":7}
                        """, MediaType.APPLICATION_JSON));

        MaxUpdatesResponse response = client.getUpdates(null);

        assertEquals(7L, response.marker());
        assertEquals(42L, response.updates().getFirst().chatId());
        assertEquals("/list", response.updates().getFirst().text());
    }

    @Test
    void shouldGetUpdatesWithMarker() {
        server.expect(requestTo("http://localhost/updates?timeout=25&marker=7"))
                .andExpect(method(GET))
                .andExpect(queryParam("marker", "7"))
                .andRespond(withSuccess("{\"updates\":[],\"marker\":8}", MediaType.APPLICATION_JSON));

        MaxUpdatesResponse response = client.getUpdates(7L);

        assertEquals(8L, response.marker());
    }
}
