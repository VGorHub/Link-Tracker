package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Link;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {

    List<Link> findAll();

    List<Link> claimNextBatch(int limit, Instant checkedBefore);

    Optional<Link> findById(long linkId);

    Optional<Link> findByUrl(String url);

    Link save(Link link);

    void deleteById(long linkId);
}
