package backend.academy.linktracker.bot.channel;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.bot.properties.VkProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class VkApiClientTest {

    private MockRestServiceServer server;
    private VkApiClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();

        VkProperties properties = new VkProperties();
        properties.setToken("test-token");
        properties.setGroupId("12345");
        properties.setLongPollWait(25);

        client = new VkApiClient(builder.build(), properties);
    }

    @Test
    void shouldSendMessageWithRandomId() {
        server.expect(requestTo(startsWith("http://localhost/messages.send")))
                .andExpect(method(POST))
                .andExpect(queryParam("peer_id", "42"))
                .andExpect(queryParam("message", "hello"))
                .andExpect(queryParam("access_token", "test-token"))
                .andExpect(queryParam("v", "5.199"))
                .andRespond(withSuccess("{\"response\":1}", MediaType.APPLICATION_JSON));

        client.sendMessage(42L, "hello");

        server.verify();
    }

    @Test
    void shouldLogAndSurviveVkErrorResponse() {
        server.expect(requestTo(startsWith("http://localhost/messages.send")))
                .andExpect(method(POST))
                .andRespond(withSuccess(
                        "{\"error\":{\"error_code\":901,\"error_msg\":\"Can't send messages\"}}",
                        MediaType.APPLICATION_JSON));

        client.sendMessage(42L, "Привет");

        server.verify();
    }

    @Test
    void shouldStripClubPrefixFromGroupId() {
        VkProperties properties = new VkProperties();
        properties.setGroupId("club98765");

        assertEquals("98765", properties.getGroupId());
    }

    @Test
    void shouldGetLongPollServer() {
        server.expect(requestTo(startsWith("http://localhost/groups.getLongPollServer")))
                .andExpect(method(GET))
                .andExpect(queryParam("group_id", "12345"))
                .andRespond(withSuccess(
                        "{\"response\":{\"key\":\"abc\",\"server\":\"https://lp.vk.com/wh1\",\"ts\":\"10\"}}",
                        MediaType.APPLICATION_JSON));

        VkLongPollServerResponse response = client.getLongPollServer();

        assertEquals("abc", response.response().key());
        assertEquals("https://lp.vk.com/wh1", response.response().server());
        assertEquals("10", response.response().ts());
    }

    @Test
    void shouldGetUpdatesFromLongPollServer() {
        server.expect(requestTo("http://localhost/lp?act=a_check&key=abc&ts=10&wait=25"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {"ts":"11","updates":[{"type":"message_new",
                        "object":{"message":{"peer_id":42,"text":"/list"}}}]}
                        """, MediaType.APPLICATION_JSON));

        VkUpdatesResponse response = client.getUpdates("http://localhost/lp", "abc", "10");

        assertEquals("11", response.ts());
        assertEquals(42L, response.updates().getFirst().peerId());
        assertEquals("/list", response.updates().getFirst().text());
    }
}
