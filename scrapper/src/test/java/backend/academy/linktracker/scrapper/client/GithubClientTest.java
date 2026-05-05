package backend.academy.linktracker.scrapper.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GithubClientTest {

    private MockRestServiceServer server;
    private GithubClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new GithubClient(builder.build());
    }

    @Test
    void shouldLoadRepository() {
        server.expect(requestTo("http://localhost/repos/test-owner/test-repo"))
                .andExpect(method(GET))
                .andRespond(withSuccess(
                        "{\"fullName\":\"test-owner/test-repo\",\"updated_at\":\"2025-01-01T00:00:00Z\",\"pushedAt\":\"2025-01-01T00:00:00Z\"}",
                        MediaType.APPLICATION_JSON));

        Optional<GithubRepositoryResponse> response =
                client.getRepository(new GithubParsedLink("test-owner", "test-repo"));

        assertTrue(response.isPresent());
        assertEquals("test-owner/test-repo", response.orElseThrow().fullName());
    }

    @Test
    void shouldThrowExternalClientExceptionOnError() {
        server.expect(requestTo("http://localhost/repos/test-owner/test-repo"))
                .andExpect(method(GET))
                .andRespond(withServerError());
        GithubParsedLink parsedLink = new GithubParsedLink("test-owner", "test-repo");

        ExternalClientException exception =
                assertThrows(ExternalClientException.class, () -> client.getRepository(parsedLink));

        assertEquals("Ошибка при обращении к GitHub. HTTP status: 500", exception.getMessage());
    }

    @Test
    void shouldLoadLatestIssueOrPullRequest() {
        server.expect(
                        requestTo(
                                "http://localhost/repos/test-owner/test-repo/issues?sort=created&direction=desc&per_page=1&state=all"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        [{
                          "id": 11,
                          "title": "New issue",
                          "body": "Issue body",
                          "created_at": "2025-01-02T00:00:00Z",
                          "user": {"login":"octocat"}
                        }]
                        """, MediaType.APPLICATION_JSON));

        Optional<GithubIssueResponse> response =
                client.getLatestIssueOrPullRequest(new GithubParsedLink("test-owner", "test-repo"));

        assertTrue(response.isPresent());
        assertEquals(11L, response.orElseThrow().id());
        assertEquals("octocat", response.orElseThrow().user().login());
    }

    @Test
    void shouldReturnEmptyWhenNoIssuesFound() {
        server.expect(
                        requestTo(
                                "http://localhost/repos/test-owner/test-repo/issues?sort=created&direction=desc&per_page=1&state=all"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        Optional<GithubIssueResponse> response =
                client.getLatestIssueOrPullRequest(new GithubParsedLink("test-owner", "test-repo"));

        assertFalse(response.isPresent());
    }
}
