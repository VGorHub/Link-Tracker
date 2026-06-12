package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.scrapper.properties.NotificationProperties;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RawUpdateHeartbeatScheduler {

    public static final String HEARTBEAT_URL = "system:heartbeat";
    public static final long HEARTBEAT_CHAT_ID = 0L;

    private static final String HEARTBEAT_DESCRIPTION = "Служебное событие для продвижения времени потоковой обработки";

    private final KafkaTemplate<String, RawLinkUpdate> kafkaTemplate;
    private final NotificationProperties notificationProperties;

    @PostConstruct
    void logInitialized() {
        log.atInfo()
                .addKeyValue("intervalMs", notificationProperties.getKafka().getHeartbeatIntervalMs())
                .log("Raw update heartbeat scheduler initialized");
    }

    @Scheduled(fixedDelayString = "${app.notification.kafka.heartbeat-interval-ms:30000}")
    void sendHeartbeat() {
        RawLinkUpdate heartbeat =
                new RawLinkUpdate(HEARTBEAT_CHAT_ID, HEARTBEAT_URL, HEARTBEAT_DESCRIPTION, List.of(HEARTBEAT_CHAT_ID));
        String topic = notificationProperties.getKafka().getRawUpdatesTopic();

        kafkaTemplate.send(topic, HEARTBEAT_URL, heartbeat).whenComplete((result, exception) -> {
            if (exception != null) {
                log.atWarn()
                        .setMessage("Failed to send heartbeat to Kafka")
                        .addKeyValue("topic", topic)
                        .setCause(exception)
                        .log();
                return;
            }

            log.atDebug().addKeyValue("topic", topic).log("Heartbeat sent to Kafka");
        });
    }
}
