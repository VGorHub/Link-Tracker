package backend.academy.linktracker.ai.kafka;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProcessedLinkUpdatePublisher {

    private final KafkaTemplate<String, ProcessedLinkUpdate> kafkaTemplate;
    private final AiAgentProperties properties;

    public void publish(ProcessedLinkUpdate update) {
        String key = String.valueOf(update.id());
        String topic = properties.getKafka().getOutputTopic();

        kafkaTemplate.send(topic, key, update).whenComplete((result, exception) -> {
            if (exception != null) {
                log.atError()
                        .setMessage("Failed to publish processed update to Kafka")
                        .addKeyValue("topic", topic)
                        .addKeyValue("linkId", update.id())
                        .setCause(exception)
                        .log();
                return;
            }

            log.atInfo()
                    .addKeyValue("topic", result.getRecordMetadata().topic())
                    .addKeyValue("offset", result.getRecordMetadata().offset())
                    .addKeyValue("linkId", update.id())
                    .log("Processed update published to Kafka");
        });
    }
}
