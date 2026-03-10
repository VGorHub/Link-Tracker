package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.scrapper.AddLinkRequest;
import backend.academy.linktracker.bot.dto.scrapper.ApiErrorResponse;
import backend.academy.linktracker.bot.dto.scrapper.LinkResponse;
import backend.academy.linktracker.bot.dto.scrapper.ListLinksResponse;
import backend.academy.linktracker.bot.dto.scrapper.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScrapperClient {

    private static final String TG_CHAT_ID_HEADER = "Tg-Chat-Id";
    public static final String CHAT_ID = "chatId";
    public static final String LINKS = "/links";

    private final RestClient scrapperRestClient;

    public void registerChat(long chatId) {
        scrapperRestClient
                .post()
                .uri("/tg-chat/{id}", chatId)
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, response) -> {
                    throw buildException(response);
                })
                .toBodilessEntity();

        log.atInfo().addKeyValue(CHAT_ID, chatId).log("Chat registered in scrapper");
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
        ListLinksResponse response = scrapperRestClient
                .get()
                .uri(LINKS)
                .header(TG_CHAT_ID_HEADER, String.valueOf(chatId))
                .retrieve()
                .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                    throw buildException(httpResponse);
                })
                .body(ListLinksResponse.class);

        log.atInfo()
                .addKeyValue(CHAT_ID, chatId)
                .addKeyValue("linksCount", response == null ? null : response.size())
                .log("Links loaded from scrapper");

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
                .addKeyValue("link", request.link())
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
                .addKeyValue("link", request.link())
                .log("Link removed from scrapper");

        return response;
    }

    private ScrapperClientException buildException(org.springframework.http.client.ClientHttpResponse response)
            throws java.io.IOException {

        ApiErrorResponse error = null;

        try {
            error = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(response.getBody(), ApiErrorResponse.class);
        } catch (Exception exception) {
            log.atDebug()
                .setCause(exception)
                .log("Failed to parse scrapper error response body");
        }

        String description = error != null && error.exceptionMessage() != null
                ? error.exceptionMessage()
                : "Ошибка при обращении к scrapper";

        return new ScrapperClientException(response.getStatusCode().value(), description);
    }
}
