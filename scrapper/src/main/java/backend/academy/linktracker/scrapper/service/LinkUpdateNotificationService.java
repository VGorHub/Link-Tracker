package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private final SubscriptionRepository subscriptionRepository;
    private final BotClient botClient;

    public void notifyAboutUpdate(Link link, String description) {
        List<Long> chatIds = subscriptionRepository.findChatIdsByLinkId(link.getId());

        if (chatIds.isEmpty()) {
            return;
        }

        LinkUpdateRequest request = new LinkUpdateRequest(link.getId(), link.getUrl(), description, chatIds);

        botClient.sendUpdate(request);
    }
}
