package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.orm.OrmSubscriptionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrmSubscriptionJpaRepository extends JpaRepository<OrmSubscriptionEntity, Long> {

    @EntityGraph(attributePaths = {"chat", "link", "tags"})
    Optional<OrmSubscriptionEntity> findByChatTelegramChatIdAndLinkId(long telegramChatId, long linkId);

    @EntityGraph(attributePaths = {"chat", "link", "tags"})
    List<OrmSubscriptionEntity> findAllByChatTelegramChatIdOrderById(long telegramChatId);

    @EntityGraph(attributePaths = {"chat", "link", "tags"})
    List<OrmSubscriptionEntity> findAllByLinkIdOrderById(long linkId);

    @Query(
            "select s.chat.telegramChatId from OrmSubscriptionEntity s where s.link.id = :linkId order by s.chat.telegramChatId")
    List<Long> findChatIdsByLinkId(long linkId);

    void deleteByChatTelegramChatIdAndLinkId(long telegramChatId, long linkId);

    void deleteAllByChatTelegramChatId(long telegramChatId);

    void deleteAllByLinkId(long linkId);
}
