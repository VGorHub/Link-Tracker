package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @deprecated Деактивирован после интеграции AI Agent. Оставлен для примера отказоустойчивая
 *     прямая отправка уведомлений scrapper->bot по HTTP с circuit breaker и fallback HTTP->Kafka.
 */
@Deprecated(forRemoval = false)
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "http")
public class HttpLinkUpdateSender implements LinkUpdateSender {

    private final BotClient botClient;
    private final KafkaLinkUpdateProducer kafkaLinkUpdateProducer;

    @Override
    @CircuitBreaker(name = "notificationHttp", fallbackMethod = "sendUpdateFallback")
    public void sendUpdate(LinkUpdateRequest request) {
        botClient.sendUpdate(request);
    }

    void sendUpdateFallback(LinkUpdateRequest request, Throwable throwable) {
        log.atWarn()
                .addKeyValue("linkId", request.getId())
                .addKeyValue("url", request.getUrl())
                .setCause(throwable)
                .log("Notification HTTP send unavailable, falling back to Kafka");

        kafkaLinkUpdateProducer.send(request);
    }
}
