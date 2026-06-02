package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import io.micrometer.core.annotation.Timed;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Timed(
        value = "request_duration_ms_total",
        extraTags = {"scope", "external_source", "scope_type", "github"},
        histogram = true)
public class GithubClient {

    private static final String GITHUB_SOURCE = "GitHub";

    private final RestClient githubRestClient;

    public Optional<GithubRepositoryResponse> getRepository(GithubParsedLink parsedLink) {
        GithubRepositoryResponse response = githubRestClient
                .get()
                .uri(ClientUriHelper.githubRepository(parsedLink))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(GithubRepositoryResponse.class);

        return Optional.ofNullable(response);
    }

    public Optional<GithubIssueResponse> getLatestIssueOrPullRequest(GithubParsedLink parsedLink) {
        List<GithubIssueResponse> response = githubRestClient
                .get()
                .uri(ClientUriHelper.githubLatestIssueOrPullRequest(parsedLink))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(new ParameterizedTypeReference<>() {});

        return Optional.ofNullable(response).filter(items -> !items.isEmpty()).map(List::getFirst);
    }

    private ExternalClientException buildException(ClientHttpResponse response) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + GITHUB_SOURCE + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
