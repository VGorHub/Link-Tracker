package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId);

    List<Subscription> findAllByChatId(long chatId);

    List<TrackedLink> findTrackedLinksByChatId(long chatId);

    List<Subscription> findAllByLinkId(long linkId);

    List<Long> findChatIdsByLinkId(long linkId);

    List<TelegramChat> findChatsByLinkId(long linkId);

    void deleteByChatIdAndLinkId(long chatId, long linkId);

    void deleteAllByChatId(long chatId);

    void deleteAllByLinkId(long linkId);
}
