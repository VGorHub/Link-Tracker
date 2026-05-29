package backend.academy.linktracker.ai.kafka;

import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.service.LinkUpdateProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RawLinkUpdateConsumer {

    private final LinkUpdateProcessor processor;

    @KafkaListener(topics = "${ai-agent.kafka.input-topic}")
    public void consume(@Payload RawLinkUpdate update) {
        log.atInfo().addKeyValue("linkId", update.id()).log("Raw update received from Kafka");
        processor.process(update);
    }
}
