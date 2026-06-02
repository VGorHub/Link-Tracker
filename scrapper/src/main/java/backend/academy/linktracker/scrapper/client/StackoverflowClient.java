package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswersResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentsResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionsResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import io.micrometer.core.annotation.Timed;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Timed(
        value = "request_duration_ms_total",
        extraTags = {"scope", "external_source", "scope_type", "stackoverflow"},
        histogram = true)
public class StackoverflowClient {

    private static final String STACKOVERFLOW_SOURCE = "StackOverflow";

    private final RestClient stackoverflowRestClient;
    private final StackoverflowProperties stackoverflowProperties;

    public Optional<StackoverflowQuestionItemResponse> getQuestion(long questionId) {
        StackoverflowQuestionsResponse response = stackoverflowRestClient
                .get()
                .uri(ClientUriHelper.stackoverflowQuestion(questionId, stackoverflowProperties))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowQuestionsResponse.class);

        return Optional.ofNullable(response)
                .map(StackoverflowQuestionsResponse::items)
                .filter(items -> !items.isEmpty())
                .map(List::getFirst);
    }

    public Optional<StackoverflowAnswerItemResponse> getLatestAnswer(long questionId) {
        StackoverflowAnswersResponse response = stackoverflowRestClient
                .get()
                .uri(ClientUriHelper.stackoverflowLatestAnswer(questionId, stackoverflowProperties))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowAnswersResponse.class);

        return Optional.ofNullable(response)
                .map(StackoverflowAnswersResponse::items)
                .filter(items -> !items.isEmpty())
                .map(List::getFirst);
    }

    public Optional<StackoverflowCommentItemResponse> getLatestComment(long questionId) {
        StackoverflowCommentsResponse response = stackoverflowRestClient
                .get()
                .uri(ClientUriHelper.stackoverflowLatestComment(questionId, stackoverflowProperties))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(StackoverflowCommentsResponse.class);

        return Optional.ofNullable(response)
                .map(StackoverflowCommentsResponse::items)
                .filter(items -> !items.isEmpty())
                .map(List::getFirst);
    }

    private ExternalClientException buildException(ClientHttpResponse response) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + STACKOVERFLOW_SOURCE + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
