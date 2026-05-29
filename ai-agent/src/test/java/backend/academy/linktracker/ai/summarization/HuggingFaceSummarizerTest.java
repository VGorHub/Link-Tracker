package backend.academy.linktracker.ai.summarization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class HuggingFaceSummarizerTest {

    private static final String MODEL = "yandex/YandexGPT-5-Lite-8B-instruct";

    private MockRestServiceServer server;
    private HuggingFaceSummarizer summarizer;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost");
        server = MockRestServiceServer.bindTo(builder).build();

        AiAgentProperties properties = new AiAgentProperties();
        properties.getSummarization().getApi().setModel(MODEL);
        properties.getSummarization().getApi().setMaxLength(130);
        properties.getSummarization().getApi().setMinLength(30);

        summarizer = new HuggingFaceSummarizer(builder.build(), properties);
    }

    @Test
    void shouldReturnSummaryFromApiResponse() {
        server.expect(requestTo("http://localhost/" + MODEL))
                .andExpect(method(POST))
                .andRespond(withSuccess("""
                        [{"summary_text": "краткое содержание обновления"}]
                        """, MediaType.APPLICATION_JSON));

        String summary = summarizer.summarize("очень длинный исходный текст обновления");

        assertEquals("краткое содержание обновления", summary);
        server.verify();
    }

    @Test
    void shouldThrowOnEmptyApiResponse() {
        server.expect(requestTo("http://localhost/" + MODEL))
                .andExpect(method(POST))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertThrows(
                SummarizationException.class, () -> summarizer.summarize("очень длинный исходный текст обновления"));
    }
}
