package backend.academy.linktracker.scrapper.repository.memory;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnInMemoryAccess;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnInMemoryAccess
public class InMemorySubscriptionRepository implements SubscriptionRepository {

    private final LinkRepository linkRepository;
    private final TelegramChatRepository telegramChatRepository;
    private final Map<Long, Map<Long, Subscription>> subscriptionsByChatId = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, Subscription>> subscriptionsByLinkId = new ConcurrentHashMap<>();

    public InMemorySubscriptionRepository(
            LinkRepository linkRepository, TelegramChatRepository telegramChatRepository) {
        this.linkRepository = linkRepository;
        this.telegramChatRepository = telegramChatRepository;
    }

    @Override
    public Subscription save(Subscription subscription) {
        subscriptionsByChatId
                .computeIfAbsent(subscription.getChatId(), ignored -> new ConcurrentHashMap<>())
                .put(subscription.getLinkId(), subscription);
        subscriptionsByLinkId
                .computeIfAbsent(subscription.getLinkId(), ignored -> new ConcurrentHashMap<>())
                .put(subscription.getChatId(), subscription);
        return subscription;
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId) {
        return Optional.ofNullable(
                subscriptionsByChatId.getOrDefault(chatId, Map.of()).get(linkId));
    }

    @Override
    public List<Subscription> findAllByChatId(long chatId) {
        return new ArrayList<>(
                subscriptionsByChatId.getOrDefault(chatId, Map.of()).values());
    }

    @Override
    public List<TrackedLink> findTrackedLinksByChatId(long chatId) {
        return findAllByChatId(chatId).stream()
                .map(subscription -> linkRepository
                        .findById(subscription.getLinkId())
                        .map(link -> new TrackedLink(link.getId(), link.getUrl(), subscription.getTags()))
                        .orElseThrow(() -> new LinkNotFoundException(subscription.getLinkId())))
                .toList();
    }

    @Override
    public List<Subscription> findAllByLinkId(long linkId) {
        return new ArrayList<>(
                subscriptionsByLinkId.getOrDefault(linkId, Map.of()).values());
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return subscriptionsByLinkId.getOrDefault(linkId, Map.of()).values().stream()
                .map(Subscription::getChatId)
                .toList();
    }

    @Override
    public List<TelegramChat> findChatsByLinkId(long linkId) {
        return findChatIdsByLinkId(linkId).stream()
                .map(chatId -> telegramChatRepository
                        .findById(chatId)
                        .orElseGet(() -> new TelegramChat(chatId, ChatChannel.TELEGRAM)))
                .toList();
    }

    @Override
    public void deleteByChatIdAndLinkId(long chatId, long linkId) {
        Map<Long, Subscription> chatSubscriptions = subscriptionsByChatId.get(chatId);
        if (chatSubscriptions != null) {
            chatSubscriptions.remove(linkId);
            if (chatSubscriptions.isEmpty()) {
                subscriptionsByChatId.remove(chatId);
            }
        }

        Map<Long, Subscription> linkSubscriptions = subscriptionsByLinkId.get(linkId);
        if (linkSubscriptions != null) {
            linkSubscriptions.remove(chatId);
            if (linkSubscriptions.isEmpty()) {
                subscriptionsByLinkId.remove(linkId);
            }
        }
    }

    @Override
    public void deleteAllByChatId(long chatId) {
        List<Subscription> subscriptions = findAllByChatId(chatId);
        subscriptions.forEach(
                subscription -> deleteByChatIdAndLinkId(subscription.getChatId(), subscription.getLinkId()));
    }

    @Override
    public void deleteAllByLinkId(long linkId) {
        List<Subscription> subscriptions = findAllByLinkId(linkId);
        subscriptions.forEach(
                subscription -> deleteByChatIdAndLinkId(subscription.getChatId(), subscription.getLinkId()));
    }
}
