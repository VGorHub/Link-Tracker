package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.ApiErrorResponse;
import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.ListSourcesResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.annotation.Timed;
import java.io.IOException;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
@Timed(
        value = "command_duration_ms_total",
        extraTags = {"scope", "scrapper_sync_api", "scope_type", "rest"},
        histogram = true)
public class ScrapperClient {

    private static final String TG_CHAT_ID_HEADER = "Tg-Chat-Id";
    private static final String CHANNEL_HEADER = "Channel";
    public static final String CHAT_ID = "chatId";
    public static final String LINKS = "/links";

    private final RestClient scrapperRestClient;

    public void registerChat(long chatId) {
        registerChat(chatId, ChatChannel.TELEGRAM);
    }

    public void registerChat(long chatId, ChatChannel channel) {
        scrapperRestClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .header(CHANNEL_HEADER, channel.getValue())
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw buildException(response);
                })
                .toBodilessEntity();

        log.atInfo()
                .addKeyValue(CHAT_ID, chatId)
                .addKeyValue("channel", channel)
                .log("Chat registered in scrapper");
    }

    public void deleteChat(long chatId) {
        scrapperRestClient
                .delete()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw buildException(response);
                })
                .toBodilessEntity();

        log.atInfo().addKeyValue(CHAT_ID, chatId).log("Chat deleted from scrapper");
    }

    public ListLinksResponse getLinks(long chatId) {
        return getLinks(chatId, null);
    }

    public ListLinksResponse getLinks(long chatId, String tag) {
        ListLinksResponse response = scrapperRestClient
                .get()
                .uri(buildLinksUri(tag))
                .header(TG_CHAT_ID_HEADER, String.valueOf(chatId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(ListLinksResponse.class);

        log.atInfo()
                .addKeyValue(CHAT_ID, chatId)
                .addKeyValue("tag", tag)
                .addKeyValue("linksCount", response == null ? null : response.getSize())
                .log("Links loaded from scrapper");

        return response;
    }

    private URI buildLinksUri(String tag) {
        if (tag == null || tag.isBlank()) {
            return URI.create(LINKS);
        }

        return URI.create("%s?tag=%s".formatted(LINKS, tag.trim()));
    }

    public ListSourcesResponse getSources() {
        ListSourcesResponse response = scrapperRestClient
                .get()
                .uri(LINKS + "/sources")
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(ListSourcesResponse.class);

        log.atInfo()
                .addKeyValue(
                        "sourcesCount",
                        response == null ? null : response.getSources().size())
                .log("Supported sources loaded from scrapper");

        return response;
    }

    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        LinkResponse response = scrapperRestClient
                .post()
                .uri(LINKS)
                .header(TG_CHAT_ID_HEADER, String.valueOf(chatId))
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (clientRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(LinkResponse.class);

        log.atInfo()
                .addKeyValue(CHAT_ID, chatId)
                .addKeyValue("link", request.getLink())
                .log("Link added in scrapper");

        return response;
    }

    public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
        LinkResponse response = scrapperRestClient
                .method(org.springframework.http.HttpMethod.DELETE)
                .uri(LINKS)
                .header(TG_CHAT_ID_HEADER, String.valueOf(chatId))
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (clientRequest, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(LinkResponse.class);

        log.atInfo()
                .addKeyValue(CHAT_ID, chatId)
                .addKeyValue("link", request.getLink())
                .log("Link removed from scrapper");

        return response;
    }

    private ScrapperClientException buildException(org.springframework.http.client.ClientHttpResponse response)
            throws IOException {

        ApiErrorResponse error = null;

        try {
            error = new ObjectMapper().readValue(response.getBody(), ApiErrorResponse.class);
        } catch (Exception exception) {
            log.atDebug().setCause(exception).log("Failed to parse scrapper error response body");
        }

        String description =
                error != null && error.getMessage() != null ? error.getMessage() : "Ошибка при обращении к scrapper";

        return new ScrapperClientException(response.getStatusCode().value(), description);
    }
}
