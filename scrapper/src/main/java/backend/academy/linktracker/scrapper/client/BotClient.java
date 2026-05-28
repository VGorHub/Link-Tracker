package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.exception.BotClientException;
import backend.academy.linktracker.scrapper.exception.NonRetryableHttpStatusException;
import backend.academy.linktracker.scrapper.exception.RetryableHttpStatusException;
import backend.academy.linktracker.scrapper.properties.HttpRetryProperties;
import io.github.resilience4j.retry.annotation.Retry;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotClient {

    private static final String NOTIFICATION_RETRY = "notificationHttp";

    private final RestClient botRestClient;
    private final HttpRetryProperties httpRetryProperties;

    @Retry(name = NOTIFICATION_RETRY)
    public void sendUpdate(LinkUpdateRequest request) {
        try {
            botRestClient
                    .post()
                    .uri("/updates")
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (clientRequest, clientResponse) -> {
                        throw buildStatusException(clientResponse);
                    })
                    .toBodilessEntity();
        } catch (ResourceAccessException exception) {
            throw new RetryableHttpStatusException("Ошибка при отправке обновления в bot", exception);
        } catch (RestClientException exception) {
            throw new NonRetryableHttpStatusException("Ошибка при отправке обновления в bot", exception);
        }

        log.atInfo()
                .addKeyValue("linkId", request.getId())
                .addKeyValue("url", request.getUrl())
                .addKeyValue(
                        "chatCount",
                        request.getTgChatIds() == null
                                ? 0
                                : request.getTgChatIds().size())
                .log("Update sent to bot");
    }

    private BotClientException buildStatusException(ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        String message = "Ошибка при отправке обновления в bot. HTTP status: " + status;

        if (httpRetryProperties.getRetryableStatuses().contains(status)) {
            return new RetryableHttpStatusException(message);
        }

        return new NonRetryableHttpStatusException(message);
    }
}
