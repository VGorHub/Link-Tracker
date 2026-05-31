package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @deprecated Деактивирован после интеграции AI Agent: уведомления уходят в link.raw-updates
 *     через RawLinkUpdateProducer. Оставлен для примера отправка LinkUpdateRequest в топик link-updates.
 */
@Deprecated(forRemoval = false)
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaLinkUpdateSender implements LinkUpdateSender {

    private final KafkaLinkUpdateProducer kafkaLinkUpdateProducer;

    @Override
    public void sendUpdate(LinkUpdateRequest request) {
        kafkaLinkUpdateProducer.send(request);
    }
}
