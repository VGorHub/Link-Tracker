package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.properties.MaxProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaxApiClient {

    private final RestClient maxRestClient;
    private final MaxProperties maxProperties;

    public void sendMessage(long chatId, String text) {
        maxRestClient
                .post()
                .uri(uriBuilder -> uriBuilder
                        .path("/messages")
                        .queryParam("access_token", maxProperties.getToken())
                        .queryParam("chat_id", chatId)
                        .build())
                .contentType(MediaType.APPLICATION_JSON)
                .body(new MaxSendMessageRequest(text))
                .retrieve()
                .toBodilessEntity();

        log.atDebug()
                .setMessage("MAX message sent")
                .addKeyValue("chatId", chatId)
                .addKeyValue("method", "messages")
                .log();
    }

    public MaxUpdatesResponse getUpdates(Long marker) {
        return maxRestClient
                .get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/updates").queryParam("access_token", maxProperties.getToken());
                    if (marker != null) {
                        uriBuilder.queryParam("marker", marker);
                    }
                    return uriBuilder.build();
                })
                .retrieve()
                .body(MaxUpdatesResponse.class);
    }
}
