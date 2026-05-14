package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "kafka", matchIfMissing = true)
public class KafkaLinkUpdateSender implements LinkUpdateSender {

    private final KafkaTemplate<String, LinkUpdateRequest> kafkaTemplate;

    @Value("${app.notification.kafka.topic}")
    private String topic;

    @Override
    public void sendUpdate(LinkUpdateRequest request) {
        String key = String.valueOf(request.getId());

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
