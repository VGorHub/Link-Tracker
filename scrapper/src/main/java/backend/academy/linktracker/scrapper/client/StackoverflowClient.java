package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionsResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class StackoverflowClient {

    private final RestClient stackoverflowRestClient;
    private final StackoverflowProperties stackoverflowProperties;

    public StackoverflowQuestionItemResponse getQuestion(long questionId) {
        StackoverflowQuestionsResponse response = stackoverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}")
                        .queryParam("site", "stackoverflow")
                        .queryParam("key", stackoverflowProperties.getKey())
                        .queryParam("access_token", stackoverflowProperties.getAccessToken())
                        .queryParam("filter", "default")
                        .build(questionId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                    throw buildException(httpResponse, "StackOverflow");
                })
                .body(StackoverflowQuestionsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            throw new ExternalClientException("StackOverflow не вернул данные по вопросу " + questionId);
        }

        return response.items().getFirst();
    }

    private ExternalClientException buildException(ClientHttpResponse response, String source) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + source + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
