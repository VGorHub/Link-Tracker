package backend.academy.linktracker.ai.summarization;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class HuggingFaceSummarizer implements Summarizer {

    private final RestClient summarizationRestClient;
    private final AiAgentProperties properties;

    @Override
    public String summarize(String text) {
        AiAgentProperties.Summarization.Api api = properties.getSummarization().getApi();
        HuggingFaceRequest request =
                new HuggingFaceRequest(text, new HuggingFaceRequest.Parameters(api.getMaxLength(), api.getMinLength()));

        List<HuggingFaceSummaryResponse> response;
        try {
            response = summarizationRestClient
                    .post()
                    .uri("/" + api.getModel())
                    .body(request)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (RestClientException exception) {
            throw new SummarizationException("Ошибка при вызове summarization API", exception);
        }

        if (response == null || response.isEmpty() || response.getFirst().summaryText() == null) {
            throw new SummarizationException("Пустой ответ summarization API");
        }

        return response.getFirst().summaryText();
    }
}
