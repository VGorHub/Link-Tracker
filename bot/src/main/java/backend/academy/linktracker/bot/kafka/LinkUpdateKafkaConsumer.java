package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.bot.service.LinkUpdateNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateKafkaConsumer {

    private final LinkUpdateNotificationService linkUpdateNotificationService;

    @KafkaListener(topics = "${app.notification.kafka.topic}")
    public void handleUpdate(@Payload LinkUpdateRequest request) {
        log.atInfo()
                .addKeyValue("linkId", request.getId())
                .addKeyValue("url", request.getUrl())
                .log("Link update received from Kafka");

        linkUpdateNotificationService.notifyChats(request);
    }
}
