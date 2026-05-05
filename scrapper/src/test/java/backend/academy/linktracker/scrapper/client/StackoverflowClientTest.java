package backend.academy.linktracker.scrapper.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class StackoverflowClientTest {

    private MockRestServiceServer server;
    private StackoverflowClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();
        StackoverflowProperties properties = new StackoverflowProperties();
        properties.setKey("key");
        properties.setAccessToken("token");
        client = new StackoverflowClient(builder.build(), properties);
    }

    @Test
    void shouldLoadQuestion() {
        server.expect(requestTo(
                        "http://localhost/questions/42?site=stackoverflow&key=key&access_token=token&filter=default"))
                .andExpect(method(GET))
                .andRespond(withSuccess(
                        "{\"items\":[{\"question_id\":42,\"last_activity_date\":123,\"title\":\"Question\"}]}",
                        MediaType.APPLICATION_JSON));

        Optional<StackoverflowQuestionItemResponse> response = client.getQuestion(42L);

        assertTrue(response.isPresent());
        assertEquals(42L, response.orElseThrow().questionId());
    }

    @Test
    void shouldReturnEmptyWhenQuestionListIsEmpty() {
        server.expect(requestTo(
                        "http://localhost/questions/42?site=stackoverflow&key=key&access_token=token&filter=default"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"items\":[]}", MediaType.APPLICATION_JSON));

        Optional<StackoverflowQuestionItemResponse> response = client.getQuestion(42L);

        assertFalse(response.isPresent());
    }

    @Test
    void shouldThrowOnErrorResponse() {
        server.expect(requestTo(
                        "http://localhost/questions/42?site=stackoverflow&key=key&access_token=token&filter=default"))
                .andExpect(method(GET))
                .andRespond(withServerError());

        ExternalClientException exception = assertThrows(ExternalClientException.class, () -> client.getQuestion(42L));

        assertEquals("Ошибка при обращении к StackOverflow. HTTP status: 500", exception.getMessage());
    }

    @Test
    void shouldLoadLatestAnswer() {
        server.expect(
                        requestTo(
                                "http://localhost/questions/42/answers?site=stackoverflow&key=key&access_token=token&filter=withbody&sort=creation&order=desc&pagesize=1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {"items":[{"answer_id":7,"creation_date":321,"body":"Answer","owner":{"display_name":"Jon"}}]}
                        """, MediaType.APPLICATION_JSON));

        Optional<StackoverflowAnswerItemResponse> response = client.getLatestAnswer(42L);

        assertTrue(response.isPresent());
        assertEquals(7L, response.orElseThrow().answerId());
        assertEquals("Jon", response.orElseThrow().owner().displayName());
    }

    @Test
    void shouldLoadLatestComment() {
        server.expect(
                        requestTo(
                                "http://localhost/questions/42/comments?site=stackoverflow&key=key&access_token=token&filter=withbody&sort=creation&order=desc&pagesize=1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {"items":[{"comment_id":9,"creation_date":333,"body":"Comment","owner":{"display_name":"Kate"}}]}
                        """, MediaType.APPLICATION_JSON));

        Optional<StackoverflowCommentItemResponse> response = client.getLatestComment(42L);

        assertTrue(response.isPresent());
        assertEquals(9L, response.orElseThrow().commentId());
        assertEquals("Kate", response.orElseThrow().owner().displayName());
    }

    @Test
    void shouldReturnEmptyWhenAnswerListIsEmpty() {
        server.expect(
                        requestTo(
                                "http://localhost/questions/42/answers?site=stackoverflow&key=key&access_token=token&filter=withbody&sort=creation&order=desc&pagesize=1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"items\":[]}", MediaType.APPLICATION_JSON));

        Optional<StackoverflowAnswerItemResponse> response = client.getLatestAnswer(42L);

        assertFalse(response.isPresent());
    }
}
