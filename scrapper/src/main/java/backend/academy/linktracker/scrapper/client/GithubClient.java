package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.github.GithubRepositoryResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.LinkParserService.GithubCoordinates;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class GithubClient {

    private final RestClient githubRestClient;

    public GithubRepositoryResponse getRepository(GithubCoordinates coordinates) {
        GithubRepositoryResponse response = githubRestClient
                .get()
                .uri("/repos/{owner}/{repo}", coordinates.owner(), coordinates.repository())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                    throw buildException(httpResponse, "GitHub");
                })
                .body(GithubRepositoryResponse.class);

        if (response == null) {
            throw new ExternalClientException("GitHub вернул пустой ответ.");
        }

        return response;
    }

    private ExternalClientException buildException(ClientHttpResponse response, String source) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + source + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
