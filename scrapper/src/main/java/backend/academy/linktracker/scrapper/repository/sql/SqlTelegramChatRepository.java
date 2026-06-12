package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnSqlAccess;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnSqlAccess
public class SqlTelegramChatRepository implements TelegramChatRepository {

    private final JdbcTemplate jdbcTemplate;

    public SqlTelegramChatRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public TelegramChat save(TelegramChat telegramChat) {
        jdbcTemplate.update(
                "insert into telegram_chat (telegram_chat_id, channel) values (?, ?)",
                telegramChat.getId(),
                telegramChat.getChannel().name());
        return telegramChat;
    }

    @Override
    public void deleteById(long chatId) {
        jdbcTemplate.update("delete from telegram_chat where telegram_chat_id = ?", chatId);
    }

    @Override
    public boolean existsById(long chatId) {
        Boolean exists = jdbcTemplate.queryForObject(
                "select exists(select 1 from telegram_chat where telegram_chat_id = ?)", Boolean.class, chatId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Optional<TelegramChat> findById(long chatId) {
        return jdbcTemplate
                .query(
                        "select telegram_chat_id, channel from telegram_chat where telegram_chat_id = ?",
                        (rs, rowNum) -> SqlRepositorySupport.mapTelegramChat(rs),
                        chatId)
                .stream()
                .findFirst();
    }
}
