package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.exception.BotClientException;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotClient {

    private final RestClient botRestClient;

    public void sendUpdate(LinkUpdateRequest request) {
        try {
            botRestClient
                    .post()
                    .uri("/updates")
                    .body(request)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (clientRequest, clientResponse) -> {
                        throw buildException(clientResponse);
                    })
                    .toBodilessEntity();
        } catch (RestClientException exception) {
            throw new BotClientException("Ошибка при отправке обновления в bot", exception);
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

    private BotClientException buildException(ClientHttpResponse response) throws IOException {
        return new BotClientException("Ошибка при отправке обновления в bot. HTTP status: "
                + response.getStatusCode().value());
    }
}
