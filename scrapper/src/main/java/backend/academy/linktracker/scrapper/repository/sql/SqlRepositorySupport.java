package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class SqlRepositorySupport {

    private SqlRepositorySupport() {}

    static TelegramChat mapTelegramChat(ResultSet rs) throws SQLException {
        return new TelegramChat(rs.getLong("telegram_chat_id"), ChatChannel.valueOf(rs.getString("channel")));
    }

    static Link mapLink(ResultSet rs) throws SQLException {
        return new Link(
                rs.getLong("id"),
                rs.getString("url"),
                LinkSource.valueOf(rs.getString("source_type")),
                rs.getString("last_snapshot"),
                toInstant(rs.getTimestamp("last_checked_at")));
    }

    static Subscription mapSubscription(ResultSet rs) throws SQLException {
        return new Subscription(rs.getLong("telegram_chat_id"), rs.getLong("link_id"), mapTags(rs.getArray("tags")));
    }

    static TrackedLink mapTrackedLink(ResultSet rs) throws SQLException {
        return new TrackedLink(rs.getLong("id"), rs.getString("url"), mapTags(rs.getArray("tags")));
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }

    private static List<String> mapTags(java.sql.Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return List.of();
        }

        String[] tags = (String[]) sqlArray.getArray();
        if (tags == null || tags.length == 0) {
            return List.of();
        }

        List<String> result = new ArrayList<>(tags.length);
        result.addAll(Arrays.asList(tags));
        return result;
    }
}
