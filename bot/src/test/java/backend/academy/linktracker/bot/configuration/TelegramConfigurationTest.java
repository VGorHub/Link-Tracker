package backend.academy.linktracker.bot.configuration;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.GetUpdates;
import java.io.IOException;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

class TelegramConfigurationTest {

    private static final Duration CLIENT_TIMEOUT = Duration.ofMillis(100);
    private static final Duration EXTERNAL_SERVICE_DELAY = Duration.ofSeconds(1);

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort().usingFilesUnderClasspath("wiremock/telegram-timeout"))
            .build();

    private TelegramBot telegramBot;

    @AfterEach
    void shutdownTelegramBot() {
        if (telegramBot != null) {
            telegramBot.shutdown();
        }
    }

    @Test
    void shouldFailWhenTelegramApiResponseExceedsReadTimeout() {
        telegramBot = new TelegramConfiguration().telegramBot(telegramProperties());
        GetUpdates getUpdates = new GetUpdates();

        long startedAt = System.nanoTime();
        RuntimeException exception = assertThrows(RuntimeException.class, () -> telegramBot.execute(getUpdates));
        Duration elapsed = Duration.ofNanos(System.nanoTime() - startedAt);

        assertInstanceOf(IOException.class, exception.getCause());
        assertTrue(
                elapsed.compareTo(EXTERNAL_SERVICE_DELAY) < 0,
                () -> "HTTP call should fail before external service delay; elapsed=" + elapsed);
    }

    private static TelegramProperties telegramProperties() {
        TelegramProperties properties = new TelegramProperties();
        properties.setUrl(wireMock.baseUrl() + "/bot");
        properties.setToken("test-token");
        properties.setConnectTimeout(CLIENT_TIMEOUT);
        properties.setReadTimeout(CLIENT_TIMEOUT);
        properties.setUpdateListenerSleep(Duration.ofMillis(10));
        return properties;
    }
}
