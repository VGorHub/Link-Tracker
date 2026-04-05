package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswersResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentsResponse;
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

    private static final String STACKOVERFLOW_SOURCE = "StackOverflow";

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
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowQuestionsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            throw new ExternalClientException(STACKOVERFLOW_SOURCE + " не вернул данные по вопросу " + questionId);
        }

        return response.items().getFirst();
    }

    public StackoverflowAnswerItemResponse getLatestAnswer(long questionId) {
        StackoverflowAnswersResponse response = stackoverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}/answers")
                        .queryParam("site", "stackoverflow")
                        .queryParam("key", stackoverflowProperties.getKey())
                        .queryParam("access_token", stackoverflowProperties.getAccessToken())
                        .queryParam("filter", "withbody")
                        .queryParam("sort", "creation")
                        .queryParam("order", "desc")
                        .queryParam("pagesize", 1)
                        .build(questionId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowAnswersResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return null;
        }

        return response.items().getFirst();
    }

    public StackoverflowCommentItemResponse getLatestComment(long questionId) {
        StackoverflowCommentsResponse response = stackoverflowRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/questions/{id}/comments")
                        .queryParam("site", "stackoverflow")
                        .queryParam("key", stackoverflowProperties.getKey())
                        .queryParam("access_token", stackoverflowProperties.getAccessToken())
                        .queryParam("filter", "withbody")
                        .queryParam("sort", "creation")
                        .queryParam("order", "desc")
                        .queryParam("pagesize", 1)
                        .build(questionId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowCommentsResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return null;
        }

        return response.items().getFirst();
    }

    private ExternalClientException buildException(ClientHttpResponse response) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + STACKOVERFLOW_SOURCE + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
