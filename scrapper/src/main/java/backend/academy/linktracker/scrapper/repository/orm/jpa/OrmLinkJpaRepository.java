package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.orm.OrmLinkEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrmLinkJpaRepository extends JpaRepository<OrmLinkEntity, Long> {

    Optional<OrmLinkEntity> findByUrl(String url);
}
