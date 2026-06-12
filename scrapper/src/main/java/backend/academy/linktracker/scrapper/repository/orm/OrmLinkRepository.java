package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnOrmAccess;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.OrmLinkJpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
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
        return jpaRepository.findAll().stream()
                .map(OrmRepositoryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Link> claimNextBatch(int limit, Instant checkedBefore) {
        return jpaRepository.claimNextBatch(limit, checkedBefore).stream()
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
        return OrmRepositoryMapper.toDomain(jpaRepository.save(OrmRepositoryMapper.toEntity(link)));
    }

    @Override
    public void deleteById(long linkId) {
        jpaRepository.deleteById(linkId);
    }
}
