package backend.academy.linktracker.scrapper.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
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

        StackoverflowQuestionItemResponse response = client.getQuestion(42L);

        assertEquals(42L, response.questionId());
    }

    @Test
    void shouldThrowWhenQuestionListIsEmpty() {
        server.expect(requestTo(
                        "http://localhost/questions/42?site=stackoverflow&key=key&access_token=token&filter=default"))
                .andExpect(method(GET))
                .andRespond(withSuccess("{\"items\":[]}", MediaType.APPLICATION_JSON));

        ExternalClientException exception = assertThrows(ExternalClientException.class, () -> client.getQuestion(42L));

        assertEquals("StackOverflow не вернул данные по вопросу 42", exception.getMessage());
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
}
