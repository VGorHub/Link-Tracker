package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.configuration.BotConfiguration;
import backend.academy.linktracker.scrapper.exception.BotClientException;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.properties.HttpRetryProperties;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.ResourceAccessException;

class BotClientTimeoutTest {

    private static final Duration CLIENT_TIMEOUT = Duration.ofMillis(100);
    private static final Duration EXTERNAL_SERVICE_DELAY = Duration.ofSeconds(1);

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort().usingFilesUnderClasspath("wiremock/bot-client-timeout"))
            .build();

    @Test
    void shouldFailWhenNotificationHttpCallExceedsReadTimeout() {
        BotClient client = new BotClient(new BotConfiguration().botRestClient(botProperties()), httpRetryProperties());
        LinkUpdateRequest request =
                new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));

        long startedAt = System.nanoTime();
        BotClientException exception = assertThrows(BotClientException.class, () -> client.sendUpdate(request));
        Duration elapsed = Duration.ofNanos(System.nanoTime() - startedAt);

        assertInstanceOf(ResourceAccessException.class, exception.getCause());
        assertTrue(
                elapsed.compareTo(EXTERNAL_SERVICE_DELAY) < 0,
                () -> "HTTP call should fail before external service delay; elapsed=" + elapsed);
        wireMock.verify(1, postRequestedFor(urlEqualTo("/updates")));
    }

    private static BotProperties botProperties() {
        BotProperties properties = new BotProperties();
        properties.setBaseUrl(wireMock.baseUrl());
        properties.setConnectTimeout(CLIENT_TIMEOUT);
        properties.setReadTimeout(CLIENT_TIMEOUT);
        return properties;
    }

    private static HttpRetryProperties httpRetryProperties() {
        HttpRetryProperties properties = new HttpRetryProperties();
        properties.setRetryableStatuses(Set.of(500, 502, 503, 504));
        return properties;
    }
}
