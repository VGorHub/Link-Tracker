package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.notification", name = "transport", havingValue = "http")
public class HttpLinkUpdateSender implements LinkUpdateSender {

    private final BotClient botClient;

    @Override
    public void sendUpdate(LinkUpdateRequest request) {
        botClient.sendUpdate(request);
    }
}
