package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.properties.VkProperties;
import java.net.URI;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class VkApiClient {

    private final RestClient vkRestClient;
    private final VkProperties vkProperties;

    public void sendMessage(long peerId, String text) {
        VkSendMessageResponse response = vkRestClient
                .post()
                .uri(uriBuilder -> uriBuilder
                        .path("/messages.send")
                        .queryParam("peer_id", peerId)
                        .queryParam("random_id", ThreadLocalRandom.current().nextInt(Integer.MAX_VALUE))
                        .queryParam("message", text)
                        .queryParam("access_token", vkProperties.getToken())
                        .queryParam("v", vkProperties.getApiVersion())
                        .build())
                .retrieve()
                .body(VkSendMessageResponse.class);

        if (response != null && response.error() != null) {
            log.atError()
                    .setMessage("Failed to send VK message")
                    .addKeyValue("peerId", peerId)
                    .addKeyValue("errorCode", response.error().errorCode())
                    .addKeyValue("errorMsg", response.error().errorMsg())
                    .log();
            return;
        }

        log.atDebug()
                .setMessage("VK message sent")
                .addKeyValue("peerId", peerId)
                .addKeyValue("method", "messages.send")
                .log();
    }

    public VkLongPollServerResponse getLongPollServer() {
        return vkRestClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/groups.getLongPollServer")
                        .queryParam("group_id", vkProperties.getGroupId())
                        .queryParam("access_token", vkProperties.getToken())
                        .queryParam("v", vkProperties.getApiVersion())
                        .build())
                .retrieve()
                .body(VkLongPollServerResponse.class);
    }

    public VkUpdatesResponse getUpdates(String server, String key, String ts) {
        URI uri = UriComponentsBuilder.fromUriString(server)
                .queryParam("act", "a_check")
                .queryParam("key", key)
                .queryParam("ts", ts)
                .queryParam("wait", vkProperties.getLongPollWait())
                .build()
                .toUri();

        return vkRestClient.get().uri(uri).retrieve().body(VkUpdatesResponse.class);
    }
}
