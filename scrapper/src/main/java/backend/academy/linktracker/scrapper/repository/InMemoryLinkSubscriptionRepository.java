package backend.academy.linktracker.scrapper.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkSubscriptionRepository implements LinkSubscriptionRepository {

    private final Map<Long, Set<Long>> subscriptions = new ConcurrentHashMap<>();

    @Override
    public void addSubscription(long linkId, long chatId) {
        subscriptions
                .computeIfAbsent(linkId, ignored -> ConcurrentHashMap.newKeySet())
                .add(chatId);
    }

    @Override
    public void removeSubscription(long linkId, long chatId) {
        Set<Long> chatIds = subscriptions.get(linkId);

        if (chatIds == null) {
            return;
        }

        chatIds.remove(chatId);

        if (chatIds.isEmpty()) {
            subscriptions.remove(linkId);
        }
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return new ArrayList<>(subscriptions.getOrDefault(linkId, Set.of()));
    }

    @Override
    public void deleteAllByChatId(long chatId) {
        subscriptions.values().forEach(chatIds -> chatIds.remove(chatId));
        subscriptions.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    @Override
    public void deleteAllByLinkId(long linkId) {
        subscriptions.remove(linkId);
    }
}
