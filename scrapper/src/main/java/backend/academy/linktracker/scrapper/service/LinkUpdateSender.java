package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;

/**
 * @deprecated Деактивирован после интеграции AI Agent: scrapper публикует RawLinkUpdate в топик
 *     link.raw-updates через RawLinkUpdateProducer. Оставлен для примера отказоустойчивая прямая отправка
 *     уведомлений scrapper->bot (timeout/retry/circuit breaker/fallback HTTP->Kafka).
 */
@Deprecated(forRemoval = false)
public interface LinkUpdateSender {

    void sendUpdate(LinkUpdateRequest request);
}
