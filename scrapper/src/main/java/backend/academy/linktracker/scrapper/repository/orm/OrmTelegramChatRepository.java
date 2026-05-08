package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnOrmAccess;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmTelegramChatJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnOrmAccess
public class OrmTelegramChatRepository implements TelegramChatRepository {

    private final OrmTelegramChatJpaRepository jpaRepository;

    public OrmTelegramChatRepository(OrmTelegramChatJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public TelegramChat save(TelegramChat telegramChat) {
        return OrmRepositoryMapper.toDomain(jpaRepository.save(OrmRepositoryMapper.toEntity(telegramChat)));
    }

    @Override
    public void deleteById(long chatId) {
        jpaRepository.deleteByTelegramChatId(chatId);
    }

    @Override
    public boolean existsById(long chatId) {
        return jpaRepository.existsByTelegramChatId(chatId);
    }

    @Override
    public Optional<TelegramChat> findById(long chatId) {
        return jpaRepository.findByTelegramChatId(chatId).map(OrmRepositoryMapper::toDomain);
    }
}
