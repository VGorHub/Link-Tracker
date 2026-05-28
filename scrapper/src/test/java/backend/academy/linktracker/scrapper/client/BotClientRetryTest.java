package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertThrows;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.configuration.BotConfiguration;
import backend.academy.linktracker.scrapper.exception.NonRetryableHttpStatusException;
import backend.academy.linktracker.scrapper.exception.RetryableHttpStatusException;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.properties.HttpRetryProperties;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import io.github.resilience4j.springboot3.scheduled.threadpool.autoconfigure.ContextAwareScheduledThreadPoolAutoConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(
        classes = BotClientRetryTest.TestConfig.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "app.bot.base-url=${wiremock.server.baseUrl}",
            "app.bot.connect-timeout=1s",
            "app.bot.read-timeout=2s",
            "app.http.retryable-statuses=500,502,503,504",
            "resilience4j.retry.instances.notificationHttp.max-attempts=3",
            "resilience4j.retry.instances.notificationHttp.wait-duration=10ms",
            "resilience4j.retry.instances.notificationHttp.enable-exponential-backoff=false",
            "resilience4j.retry.instances.notificationHttp.retry-exceptions="
                    + "backend.academy.linktracker.scrapper.exception.RetryableHttpStatusException"
        })
@EnableWireMock
class BotClientRetryTest {

    private static final String UPDATES_PATH = "/updates";

    @Autowired
    private BotClient botClient;

    @Test
    void shouldRetryUntilSuccessOnRetryableStatus() {
        stubFor(post(urlEqualTo(UPDATES_PATH))
                .inScenario("retryable")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("secondAttempt"));
        stubFor(post(urlEqualTo(UPDATES_PATH))
                .inScenario("retryable")
                .whenScenarioStateIs("secondAttempt")
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("thirdAttempt"));
        stubFor(post(urlEqualTo(UPDATES_PATH))
                .inScenario("retryable")
                .whenScenarioStateIs("thirdAttempt")
                .willReturn(aResponse().withStatus(204)));

        botClient.sendUpdate(request());

        verify(3, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    @Test
    void shouldRetryUpToMaxAttemptsOnServiceUnavailable() {
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(503)));
        LinkUpdateRequest request = request();

        assertThrows(RetryableHttpStatusException.class, () -> botClient.sendUpdate(request));

        verify(3, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    @Test
    void shouldNotRetryOnNonRetryableStatus() {
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(400)));
        LinkUpdateRequest request = request();

        assertThrows(NonRetryableHttpStatusException.class, () -> botClient.sendUpdate(request));

        verify(1, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    private static LinkUpdateRequest request() {
        return new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));
    }

    @Configuration
    @EnableConfigurationProperties({BotProperties.class, HttpRetryProperties.class})
    @Import({BotConfiguration.class, BotClient.class})
    @ImportAutoConfiguration({
        AopAutoConfiguration.class,
        RetryAutoConfiguration.class,
        ContextAwareScheduledThreadPoolAutoConfiguration.class
    })
    static class TestConfig {}
}
