package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.scrapper.properties.NotificationProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RawLinkUpdateProducer {

    private final KafkaTemplate<String, RawLinkUpdate> kafkaTemplate;
    private final NotificationProperties notificationProperties;

    public void send(RawLinkUpdate update) {
        String key = String.valueOf(update.getId());
        String topic = notificationProperties.getKafka().getRawUpdatesTopic();

        kafkaTemplate.send(topic, key, update).whenComplete((result, exception) -> {
            if (exception != null) {
                log.atError()
                        .setMessage("Failed to send raw link update to Kafka")
                        .addKeyValue("topic", topic)
                        .addKeyValue("linkId", update.getId())
                        .setCause(exception)
                        .log();
                return;
            }

            log.atInfo()
                    .addKeyValue("topic", result.getRecordMetadata().topic())
                    .addKeyValue("offset", result.getRecordMetadata().offset())
                    .addKeyValue("linkId", update.getId())
                    .log("Raw link update sent to Kafka");
        });
    }
}
