package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnOrmAccess;
import backend.academy.linktracker.scrapper.entity.orm.OrmLinkEntity;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmLinkJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnOrmAccess
public class OrmLinkRepository implements LinkRepository {

    private final OrmLinkJpaRepository jpaRepository;

    public OrmLinkRepository(OrmLinkJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Link> findAll() {
        return jpaRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(OrmRepositoryMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Link> findById(long linkId) {
        return jpaRepository.findById(linkId).map(OrmRepositoryMapper::toDomain);
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return jpaRepository.findByUrl(url).map(OrmRepositoryMapper::toDomain);
    }

    @Override
    public Link save(Link link) {
        OrmLinkEntity entity = link.getId() > 0
                ? jpaRepository.findById(link.getId()).orElseGet(OrmLinkEntity::new)
                : new OrmLinkEntity();
        OrmRepositoryMapper.updateEntity(entity, link);
        OrmLinkEntity saved = jpaRepository.save(entity);
        return OrmRepositoryMapper.toDomain(saved);
    }

    @Override
    public void deleteById(long linkId) {
        jpaRepository.deleteById(linkId);
    }
}
