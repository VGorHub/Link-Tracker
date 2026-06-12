package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnOrmAccess;
import backend.academy.linktracker.scrapper.entity.orm.OrmSubscriptionEntity;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmLinkJpaRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmSubscriptionJpaRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmTelegramChatJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnOrmAccess
public class OrmSubscriptionRepository implements SubscriptionRepository {

    private final OrmSubscriptionJpaRepository subscriptionJpaRepository;
    private final OrmTelegramChatJpaRepository telegramChatJpaRepository;
    private final OrmLinkJpaRepository linkJpaRepository;

    public OrmSubscriptionRepository(
            OrmSubscriptionJpaRepository subscriptionJpaRepository,
            OrmTelegramChatJpaRepository telegramChatJpaRepository,
            OrmLinkJpaRepository linkJpaRepository) {
        this.subscriptionJpaRepository = subscriptionJpaRepository;
        this.telegramChatJpaRepository = telegramChatJpaRepository;
        this.linkJpaRepository = linkJpaRepository;
    }

    @Override
    public Subscription save(Subscription subscription) {
        OrmSubscriptionEntity entity = new OrmSubscriptionEntity();
        entity.setChat(telegramChatJpaRepository
                .findByTelegramChatId(subscription.getChatId())
                .orElseThrow(() -> new ChatNotFoundException(subscription.getChatId())));
        entity.setLink(linkJpaRepository
                .findById(subscription.getLinkId())
                .orElseThrow(() -> new LinkNotFoundException(subscription.getLinkId())));
        OrmRepositoryMapper.updateTags(entity, subscription);
        return OrmRepositoryMapper.toDomain(subscriptionJpaRepository.save(entity));
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId) {
        return subscriptionJpaRepository
                .findByChatTelegramChatIdAndLinkId(chatId, linkId)
                .map(OrmRepositoryMapper::toDomain);
    }

    @Override
    public List<Subscription> findAllByChatId(long chatId) {
        return subscriptionJpaRepository.findAllByChatTelegramChatIdOrderById(chatId).stream()
                .map(OrmRepositoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<TrackedLink> findTrackedLinksByChatId(long chatId) {
        return subscriptionJpaRepository.findAllByChatTelegramChatIdOrderById(chatId).stream()
                .map(OrmRepositoryMapper::toTrackedLink)
                .toList();
    }

    @Override
    public List<Subscription> findAllByLinkId(long linkId) {
        return subscriptionJpaRepository.findAllByLinkIdOrderById(linkId).stream()
                .map(OrmRepositoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return subscriptionJpaRepository.findChatIdsByLinkId(linkId);
    }

    @Override
    public List<TelegramChat> findChatsByLinkId(long linkId) {
        return subscriptionJpaRepository.findAllByLinkIdOrderById(linkId).stream()
                .map(entity -> OrmRepositoryMapper.toDomain(entity.getChat()))
                .toList();
    }

    @Override
    @Transactional
    public void deleteByChatIdAndLinkId(long chatId, long linkId) {
        subscriptionJpaRepository.deleteByChatTelegramChatIdAndLinkId(chatId, linkId);
    }

    @Override
    @Transactional
    public void deleteAllByChatId(long chatId) {
        subscriptionJpaRepository.deleteAllByChatTelegramChatId(chatId);
    }

    @Override
    @Transactional
    public void deleteAllByLinkId(long linkId) {
        subscriptionJpaRepository.deleteAllByLinkId(linkId);
    }
}
