package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.orm.OrmLinkEntity;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrmLinkJpaRepository extends JpaRepository<OrmLinkEntity, Long> {

    Optional<OrmLinkEntity> findByUrl(String url);

    @Query(value = """
                    select id, url, source_type, last_checked_at, last_updated_at, last_snapshot, created_at
                    from link
                    where last_checked_at is null or last_checked_at < :checkedBefore
                    order by last_checked_at nulls first, id
                    for update skip locked
                    limit :limit
                    """, nativeQuery = true)
    List<OrmLinkEntity> claimNextBatch(@Param("limit") int limit, @Param("checkedBefore") Instant checkedBefore);
}
