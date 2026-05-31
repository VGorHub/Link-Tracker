package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.properties.NotificationProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * @deprecated Деактивирован после интеграции AI Agent: scrapper публикует RawLinkUpdate в
 *     link.raw-updates через RawLinkUpdateProducer. Оставлен для примера отправка LinkUpdateRequest
 *     в топик link-updates (fallback).
 */
@Deprecated(forRemoval = false)
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaLinkUpdateProducer {

    private final KafkaTemplate<String, LinkUpdateRequest> kafkaTemplate;
    private final NotificationProperties notificationProperties;

    public void send(LinkUpdateRequest request) {
        String key = String.valueOf(request.getId());
        String topic = notificationProperties.getKafka().getTopic();

        kafkaTemplate.send(topic, key, request).whenComplete((result, exception) -> {
            if (exception != null) {
                log.atError()
                        .setMessage("Failed to send link update to Kafka")
                        .addKeyValue("topic", topic)
                        .addKeyValue("key", key)
                        .addKeyValue("linkId", request.getId())
                        .setCause(exception)
                        .log();
                return;
            }

            log.atInfo()
                    .addKeyValue("topic", result.getRecordMetadata().topic())
                    .addKeyValue("partition", result.getRecordMetadata().partition())
                    .addKeyValue("offset", result.getRecordMetadata().offset())
                    .addKeyValue("linkId", request.getId())
                    .log("Link update sent to Kafka");
        });
    }
}
