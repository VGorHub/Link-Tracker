package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.orm.OrmTelegramChatEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrmTelegramChatJpaRepository extends JpaRepository<OrmTelegramChatEntity, Long> {

    boolean existsByTelegramChatId(long telegramChatId);

    Optional<OrmTelegramChatEntity> findByTelegramChatId(long telegramChatId);

    void deleteByTelegramChatId(long telegramChatId);
}
