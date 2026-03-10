package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkSubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private final LinkSubscriptionRepository linkSubscriptionRepository;
    private final BotClient botClient;

    public void notifyAboutUpdate(TrackedLink trackedLink, String description) {
        List<Long> chatIds = linkSubscriptionRepository.findChatIdsByLinkId(trackedLink.getId());

        if (chatIds.isEmpty()) {
            return;
        }

        LinkUpdateRequest request =
                new LinkUpdateRequest(trackedLink.getId(), trackedLink.getUrl(), description, chatIds);

        botClient.sendUpdate(request);
    }
}
