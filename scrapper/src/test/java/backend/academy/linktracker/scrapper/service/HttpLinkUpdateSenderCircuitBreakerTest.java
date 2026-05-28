package backend.academy.linktracker.scrapper.service;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.reset;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.configuration.BotConfiguration;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.properties.HttpRetryProperties;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.springboot3.circuitbreaker.autoconfigure.CircuitBreakerAutoConfiguration;
import io.github.resilience4j.springboot3.retry.autoconfigure.RetryAutoConfiguration;
import io.github.resilience4j.springboot3.scheduled.threadpool.autoconfigure.ContextAwareScheduledThreadPoolAutoConfiguration;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.aop.AopAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(
        classes = HttpLinkUpdateSenderCircuitBreakerTest.TestConfig.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
            "app.notification.transport=http",
            "app.bot.base-url=${wiremock.server.baseUrl}",
            "app.bot.connect-timeout=1s",
            "app.bot.read-timeout=2s",
            "app.http.retryable-statuses=500,502,503,504",
            "resilience4j.retry.instances.notificationHttp.max-attempts=1",
            "resilience4j.circuitbreaker.instances.notificationHttp.sliding-window-type=COUNT_BASED",
            "resilience4j.circuitbreaker.instances.notificationHttp.sliding-window-size=5",
            "resilience4j.circuitbreaker.instances.notificationHttp.minimum-number-of-calls=5",
            "resilience4j.circuitbreaker.instances.notificationHttp.failure-rate-threshold=100",
            "resilience4j.circuitbreaker.instances.notificationHttp.permitted-number-of-calls-in-half-open-state=2",
            "resilience4j.circuitbreaker.instances.notificationHttp.wait-duration-in-open-state=200ms",
            "resilience4j.circuitbreaker.instances.notificationHttp.automatic-transition-from-open-to-half-open-enabled=false"
        })
@EnableWireMock
class HttpLinkUpdateSenderCircuitBreakerTest {

    private static final String UPDATES_PATH = "/updates";
    private static final String INSTANCE = "notificationHttp";

    @Autowired
    private HttpLinkUpdateSender sender;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockitoBean
    private KafkaLinkUpdateProducer kafkaLinkUpdateProducer;

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        reset();
        circuitBreaker = circuitBreakerRegistry.circuitBreaker(INSTANCE);
        circuitBreaker.reset();
    }

    @Test
    void shouldOpenAfterFailureSeriesAndStopCallingService() {
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(500)));

        sendCalls(5);

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        verify(5, postRequestedFor(urlEqualTo(UPDATES_PATH)));

        sendCalls(1);

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        verify(5, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    @Test
    void shouldTransitionToHalfOpenAfterWaitDuration() {
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(500)));
        sendCalls(5);
        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());

        reset();
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(204)));

        await().atMost(Duration.ofSeconds(2)).until(() -> {
            sendCalls(1);
            return circuitBreaker.getState() == CircuitBreaker.State.HALF_OPEN;
        });
    }

    @Test
    void shouldCloseAfterSuccessfulHalfOpenCalls() {
        circuitBreaker.transitionToOpenState();
        circuitBreaker.transitionToHalfOpenState();
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(204)));

        sendCalls(2);

        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
        verify(2, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    @Test
    void shouldReturnToOpenAfterFailedHalfOpenCalls() {
        circuitBreaker.transitionToOpenState();
        circuitBreaker.transitionToHalfOpenState();
        stubFor(post(urlEqualTo(UPDATES_PATH)).willReturn(aResponse().withStatus(500)));

        sendCalls(2);

        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        verify(2, postRequestedFor(urlEqualTo(UPDATES_PATH)));
    }

    private void sendCalls(int count) {
        for (int i = 0; i < count; i++) {
            sender.sendUpdate(request());
        }
    }

    private static LinkUpdateRequest request() {
        return new LinkUpdateRequest(1L, "https://github.com/test-owner/test-repo", "updated", List.of(1L));
    }

    @Configuration
    @EnableConfigurationProperties({BotProperties.class, HttpRetryProperties.class})
    @Import({BotConfiguration.class, BotClient.class, HttpLinkUpdateSender.class})
    @ImportAutoConfiguration({
        AopAutoConfiguration.class,
        RetryAutoConfiguration.class,
        CircuitBreakerAutoConfiguration.class,
        ContextAwareScheduledThreadPoolAutoConfiguration.class
    })
    static class TestConfig {}
}
