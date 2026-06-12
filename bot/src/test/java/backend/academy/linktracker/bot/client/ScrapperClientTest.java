package backend.academy.linktracker.bot.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class ScrapperClientTest {

    private MockRestServiceServer server;
    private ScrapperClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ScrapperClient(builder.build());
    }

    @Test
    void shouldRegisterChat() {
        server.expect(requestTo("http://localhost/tg-chat/1"))
                .andExpect(method(POST))
                .andExpect(header("Channel", "TELEGRAM"))
                .andRespond(withNoContent());

        client.registerChat(1L);

        server.verify();
    }

    @Test
    void shouldRegisterChatWithMaxChannel() {
        server.expect(requestTo("http://localhost/tg-chat/1"))
                .andExpect(method(POST))
                .andExpect(header("Channel", "MAX"))
                .andRespond(withNoContent());

        client.registerChat(1L, ChatChannel.MAX);

        server.verify();
    }

    @Test
    void shouldDeleteChat() {
        server.expect(requestTo("http://localhost/tg-chat/1"))
                .andExpect(method(DELETE))
                .andRespond(withNoContent());

        client.deleteChat(1L);

        server.verify();
    }

    @Test
    void shouldLoadLinks() {
        server.expect(requestTo("http://localhost/links"))
                .andExpect(method(GET))
                .andExpect(header("Tg-Chat-Id", "1"))
                .andRespond(withSuccess(
                        "{\"links\":[{\"id\":1,\"url\":\"https://github.com/test-owner/test-repo\",\"tags\":[]}],\"size\":1}",
                        MediaType.APPLICATION_JSON));

        ListLinksResponse response = client.getLinks(1L);

        assertEquals(1, response.getSize());
        assertEquals(
                "https://github.com/test-owner/test-repo",
                response.getLinks().getFirst().getUrl());
    }

    @Test
    void shouldLoadLinksFilteredByTag() {
        server.expect(requestTo("http://localhost/links?tag=java"))
                .andExpect(method(GET))
                .andExpect(header("Tg-Chat-Id", "1"))
                .andExpect(queryParam("tag", "java"))
                .andRespond(withSuccess(
                        "{\"links\":[{\"id\":1,\"url\":\"https://github.com/test-owner/test-repo\",\"tags\":[\"java\"]}],\"size\":1}",
                        MediaType.APPLICATION_JSON));

        ListLinksResponse response = client.getLinks(1L, "java");

        assertEquals(1, response.getSize());
        assertEquals("java", response.getLinks().getFirst().getTags().getFirst());
    }

    @Test
    void shouldLoadSupportedSources() {
        server.expect(requestTo("http://localhost/links/sources"))
                .andExpect(method(GET))
                .andRespond(withSuccess(
                        "{\"sources\":[{\"name\":\"GitHub\",\"description\":\"репозитории\","
                                + "\"example\":\"https://github.com/owner/repo\"}]}",
                        MediaType.APPLICATION_JSON));

        var response = client.getSources();

        assertEquals(1, response.getSources().size());
        assertEquals("GitHub", response.getSources().getFirst().getName());
    }

    @Test
    void shouldAddLink() {
        server.expect(requestTo("http://localhost/links"))
                .andExpect(method(POST))
                .andExpect(header("Tg-Chat-Id", "1"))
                .andExpect(content().json("{\"link\":\"https://github.com/test-owner/test-repo\",\"tags\":[\"java\"]}"))
                .andRespond(withSuccess(
                        "{\"id\":1,\"url\":\"https://github.com/test-owner/test-repo\",\"tags\":[\"java\"]}",
                        MediaType.APPLICATION_JSON));

        LinkResponse response = client.addLink(
                1L, new AddLinkRequest("https://github.com/test-owner/test-repo").tags(java.util.List.of("java")));

        assertEquals(1L, response.getId());
    }

    @Test
    void shouldRemoveLink() {
        server.expect(requestTo("http://localhost/links"))
                .andExpect(method(DELETE))
                .andExpect(header("Tg-Chat-Id", "1"))
                .andExpect(content().json("{\"link\":\"https://github.com/test-owner/test-repo\"}"))
                .andRespond(withSuccess(
                        "{\"id\":1,\"url\":\"https://github.com/test-owner/test-repo\",\"tags\":[]}",
                        MediaType.APPLICATION_JSON));

        LinkResponse response = client.removeLink(1L, new RemoveLinkRequest("https://github.com/test-owner/test-repo"));

        assertEquals(1L, response.getId());
    }

    @Test
    void shouldThrowParsedScrapperException() {
        server.expect(requestTo("http://localhost/tg-chat/1"))
                .andExpect(method(POST))
                .andRespond(withServerError()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"code\":\"500\",\"message\":\"boom\"}"));

        ScrapperClientException exception = assertThrows(ScrapperClientException.class, () -> client.registerChat(1L));

        assertEquals(500, exception.getStatusCode());
        assertEquals("boom", exception.getMessage());
    }
}
