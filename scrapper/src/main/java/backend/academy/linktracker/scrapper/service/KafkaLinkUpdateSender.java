package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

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
