package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnSqlAccess;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnSqlAccess
public class SqlSubscriptionRepository implements SubscriptionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SqlSubscriptionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Subscription save(Subscription subscription) {
        Long subscriptionId =
                jdbcTemplate.queryForObject("""
                insert into subscription (chat_id, link_id)
                values ((select id from telegram_chat where telegram_chat_id = ?), ?)
                returning id
                """, Long.class, subscription.getChatId(), subscription.getLinkId());
        if (subscriptionId == null) {
            throw new IllegalStateException("Failed to generate subscription id");
        }
        saveTags(subscriptionId, subscription.getTags());
        return subscription;
    }

    @Override
    public Optional<Subscription> findByChatIdAndLinkId(long chatId, long linkId) {
        return jdbcTemplate
                .query("""
                        select tc.telegram_chat_id,
                               s.link_id,
                               array_remove(array_agg(st.tag order by st.tag), null) as tags
                        from subscription s
                        join telegram_chat tc on tc.id = s.chat_id
                        left join subscription_tag st on st.subscription_id = s.id
                        where tc.telegram_chat_id = ? and s.link_id = ?
                        group by s.id, tc.telegram_chat_id, s.link_id
                        """, (rs, rowNum) -> SqlRepositorySupport.mapSubscription(rs), chatId, linkId)
                .stream()
                .findFirst();
    }

    @Override
    public List<Subscription> findAllByChatId(long chatId) {
        return jdbcTemplate.query("""
                select tc.telegram_chat_id,
                       s.link_id,
                       array_remove(array_agg(st.tag order by st.tag), null) as tags
                from subscription s
                join telegram_chat tc on tc.id = s.chat_id
                left join subscription_tag st on st.subscription_id = s.id
                where tc.telegram_chat_id = ?
                group by s.id, tc.telegram_chat_id, s.link_id
                order by s.id
                """, (rs, rowNum) -> SqlRepositorySupport.mapSubscription(rs), chatId);
    }

    @Override
    public List<TrackedLink> findTrackedLinksByChatId(long chatId) {
        return jdbcTemplate.query("""
                select l.id,
                       l.url,
                       array_remove(array_agg(st.tag order by st.tag), null) as tags
                from subscription s
                join telegram_chat tc on tc.id = s.chat_id
                join link l on l.id = s.link_id
                left join subscription_tag st on st.subscription_id = s.id
                where tc.telegram_chat_id = ?
                group by s.id, l.id, l.url
                order by s.id
                """, (rs, rowNum) -> SqlRepositorySupport.mapTrackedLink(rs), chatId);
    }

    @Override
    public List<Subscription> findAllByLinkId(long linkId) {
        return jdbcTemplate.query("""
                select tc.telegram_chat_id,
                       s.link_id,
                       array_remove(array_agg(st.tag order by st.tag), null) as tags
                from subscription s
                join telegram_chat tc on tc.id = s.chat_id
                left join subscription_tag st on st.subscription_id = s.id
                where s.link_id = ?
                group by s.id, tc.telegram_chat_id, s.link_id
                order by s.id
                """, (rs, rowNum) -> SqlRepositorySupport.mapSubscription(rs), linkId);
    }

    @Override
    public List<Long> findChatIdsByLinkId(long linkId) {
        return jdbcTemplate.query("""
                select tc.telegram_chat_id
                from subscription s
                join telegram_chat tc on tc.id = s.chat_id
                where s.link_id = ?
                order by tc.telegram_chat_id
                """, (rs, rowNum) -> rs.getLong("telegram_chat_id"), linkId);
    }

    @Override
    public List<TelegramChat> findChatsByLinkId(long linkId) {
        return jdbcTemplate.query("""
                select tc.telegram_chat_id, tc.channel
                from subscription s
                join telegram_chat tc on tc.id = s.chat_id
                where s.link_id = ?
                order by tc.telegram_chat_id
                """, (rs, rowNum) -> SqlRepositorySupport.mapTelegramChat(rs), linkId);
    }

    @Override
    public void deleteByChatIdAndLinkId(long chatId, long linkId) {
        jdbcTemplate.update("""
                delete from subscription
                where chat_id = (select id from telegram_chat where telegram_chat_id = ?)
                  and link_id = ?
                """, chatId, linkId);
    }

    @Override
    public void deleteAllByChatId(long chatId) {
        jdbcTemplate.update("""
                delete from subscription
                where chat_id = (select id from telegram_chat where telegram_chat_id = ?)
                """, chatId);
    }

    @Override
    public void deleteAllByLinkId(long linkId) {
        jdbcTemplate.update("delete from subscription where link_id = ?", linkId);
    }

    private void saveTags(long subscriptionId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }

        jdbcTemplate.batchUpdate(
                "insert into subscription_tag (subscription_id, tag) values (?, ?)", tags, tags.size(), (ps, tag) -> {
                    ps.setLong(1, subscriptionId);
                    ps.setString(2, tag);
                });
    }
}
