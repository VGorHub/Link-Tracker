package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GithubClient {

    private static final String GITHUB_SOURCE = "GitHub";

    private final RestClient githubRestClient;

    public GithubRepositoryResponse getRepository(GithubParsedLink parsedLink) {
        GithubRepositoryResponse response = githubRestClient
                .get()
                .uri("/repos/{owner}/{repo}", parsedLink.owner(), parsedLink.repository())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(GithubRepositoryResponse.class);

        if (response == null) {
            throw new ExternalClientException("GitHub вернул пустой ответ.");
        }

        return response;
    }

    public GithubIssueResponse getLatestIssueOrPullRequest(GithubParsedLink parsedLink) {
        List<GithubIssueResponse> response = githubRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{owner}/{repo}/issues")
                        .queryParam("sort", "created")
                        .queryParam("direction", "desc")
                        .queryParam("per_page", 1)
                        .queryParam("state", "all")
                        .build(parsedLink.owner(), parsedLink.repository()))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(new org.springframework.core.ParameterizedTypeReference<>() {});

        if (response == null || response.isEmpty()) {
            return null;
        }

        return response.getFirst();
    }

    private ExternalClientException buildException(ClientHttpResponse response) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + GITHUB_SOURCE + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
