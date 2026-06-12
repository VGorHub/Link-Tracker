package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.api.dto.UpdateRecipient;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
public class LinkUpdateNotificationService {

    private final SubscriptionRepository subscriptionRepository;
    private final RawLinkUpdateProducer rawLinkUpdateProducer;

    public void notifyAboutUpdate(Link link, String description, String author) {
        List<TelegramChat> chats = subscriptionRepository.findChatsByLinkId(link.getId());

        if (chats.isEmpty()) {
            return;
        }

        List<Long> chatIds = chats.stream().map(TelegramChat::getId).toList();
        List<UpdateRecipient> recipients = chats.stream()
                .map(chat -> new UpdateRecipient(toApiChannel(chat.getChannel()), chat.getId()))
                .toList();

        RawLinkUpdate update = new RawLinkUpdate(link.getId(), link.getUrl(), description, chatIds)
                .author(author)
                .recipients(recipients);

        sendAfterCommit(update);
    }

    private void sendAfterCommit(RawLinkUpdate update) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            rawLinkUpdateProducer.send(update);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                rawLinkUpdateProducer.send(update);
            }
        });
    }

    private static ChatChannel toApiChannel(backend.academy.linktracker.scrapper.model.ChatChannel channel) {
        return channel == null ? ChatChannel.TELEGRAM : ChatChannel.valueOf(channel.name());
    }
}
