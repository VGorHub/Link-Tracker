package backend.academy.linktracker.scrapper.repository;

import java.util.List;

public interface LinkSubscriptionRepository {

    void addSubscription(long linkId, long chatId);

    void removeSubscription(long linkId, long chatId);

    List<Long> findChatIdsByLinkId(long linkId);

    void deleteAllByChatId(long chatId);

    void deleteAllByLinkId(long linkId);
}
