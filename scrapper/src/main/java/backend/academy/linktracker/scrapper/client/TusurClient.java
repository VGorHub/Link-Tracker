package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.service.link.TusurParsedLink;
import io.micrometer.core.annotation.Timed;
import java.io.IOException;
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
        extraTags = {"scope", "external_source", "scope_type", "tusur"},
        histogram = true)
public class TusurClient {

    private static final String TUSUR_SOURCE = "ТУСУР";

    private final RestClient tusurRestClient;

    public Optional<String> getPage(TusurParsedLink parsedLink) {
        String response = tusurRestClient
                .get()
                .uri(parsedLink.path())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (ignoredRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(String.class);

        return Optional.ofNullable(response);
    }

    private ExternalClientException buildException(ClientHttpResponse response) throws IOException {
        return new ExternalClientException("Ошибка при обращении к " + TUSUR_SOURCE + ". HTTP status: "
                + response.getStatusCode().value());
    }
}
