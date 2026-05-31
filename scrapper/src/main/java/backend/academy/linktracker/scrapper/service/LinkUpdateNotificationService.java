package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private final SubscriptionRepository subscriptionRepository;
    private final RawLinkUpdateProducer rawLinkUpdateProducer;

    public void notifyAboutUpdate(Link link, String description, String author) {
        List<Long> chatIds = subscriptionRepository.findChatIdsByLinkId(link.getId());

        if (chatIds.isEmpty()) {
            return;
        }

        RawLinkUpdate update = new RawLinkUpdate(link.getId(), link.getUrl(), description, chatIds).author(author);

        rawLinkUpdateProducer.send(update);
    }
}
