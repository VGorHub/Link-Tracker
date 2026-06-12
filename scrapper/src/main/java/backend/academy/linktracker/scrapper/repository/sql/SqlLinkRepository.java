package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnSqlAccess;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnSqlAccess
public class SqlLinkRepository implements LinkRepository {

    private final JdbcTemplate jdbcTemplate;

    public SqlLinkRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Link> findAll() {
        return jdbcTemplate.query(
                "select id, url, source_type, last_snapshot, last_checked_at from link order by id",
                (rs, ignoredRowNum) -> SqlRepositorySupport.mapLink(rs));
    }

    @Override
    public List<Link> claimNextBatch(int limit, Instant checkedBefore) {
        return jdbcTemplate.query(
                """
                select id, url, source_type, last_snapshot, last_checked_at
                from link
                where last_checked_at is null or last_checked_at < ?
                order by last_checked_at nulls first, id
                for update skip locked
                limit ?
                """, (rs, ignoredRowNum) -> SqlRepositorySupport.mapLink(rs), Timestamp.from(checkedBefore), limit);
    }

    @Override
    public Optional<Link> findById(long linkId) {
        return jdbcTemplate
                .query(
                        "select id, url, source_type, last_snapshot, last_checked_at from link where id = ?",
                        (rs, ignoredRowNum) -> SqlRepositorySupport.mapLink(rs),
                        linkId)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return jdbcTemplate
                .query(
                        "select id, url, source_type, last_snapshot, last_checked_at from link where url = ?",
                        (rs, ignoredRowNum) -> SqlRepositorySupport.mapLink(rs),
                        url)
                .stream()
                .findFirst();
    }

    @Override
    public Link save(Link link) {
        if (link.getId() <= 0) {
            return insert(link);
        }

        int updated = jdbcTemplate.update(
                """
                update link
                set url = ?, source_type = ?, last_checked_at = ?, last_snapshot = ?
                where id = ?
                """,
                link.getUrl(),
                link.getSource().name(),
                toTimestamp(link.getLastCheckedAt()),
                link.getLastSnapshot(),
                link.getId());
        if (updated == 0) {
            throw new LinkNotFoundException(link.getId());
        }
        return link;
    }

    @Override
    public void deleteById(long linkId) {
        jdbcTemplate.update("delete from link where id = ?", linkId);
    }

    private Link insert(Link link) {
        Long generatedId = jdbcTemplate.queryForObject(
                """
                insert into link (url, source_type, last_checked_at, last_snapshot)
                values (?, ?, ?, ?)
                returning id
                """,
                Long.class,
                link.getUrl(),
                link.getSource().name(),
                toTimestamp(link.getLastCheckedAt()),
                link.getLastSnapshot());
        if (generatedId == null) {
            throw new IllegalStateException("Failed to generate link id for " + link.getUrl());
        }
        link.setId(generatedId);
        return link;
    }

    private Timestamp toTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
