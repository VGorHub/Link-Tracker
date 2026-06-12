package backend.academy.linktracker.scrapper.repository.memory;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnInMemoryAccess;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnInMemoryAccess
public class InMemoryLinkRepository implements LinkRepository {

    private static final Comparator<Link> NEXT_BATCH_ORDER = Comparator.comparing(
                    Link::getLastCheckedAt, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparingLong(Link::getId);

    private final Map<Long, Link> linksById = new ConcurrentHashMap<>();
    private final Map<String, Long> linkIdsByUrl = new ConcurrentHashMap<>();

    @Override
    public List<Link> findAll() {
        return new ArrayList<>(linksById.values());
    }

    @Override
    public List<Link> claimNextBatch(int limit, Instant checkedBefore) {
        return linksById.values().stream()
                .filter(link -> link.getLastCheckedAt() == null
                        || link.getLastCheckedAt().isBefore(checkedBefore))
                .sorted(NEXT_BATCH_ORDER)
                .limit(limit)
                .toList();
    }

    @Override
    public Optional<Link> findById(long linkId) {
        return Optional.ofNullable(linksById.get(linkId));
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        Long linkId = linkIdsByUrl.get(url);
        if (linkId == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(linksById.get(linkId));
    }

    @Override
    public Link save(Link link) {
        linksById.put(link.getId(), link);
        linkIdsByUrl.put(link.getUrl(), link.getId());
        return link;
    }

    @Override
    public void deleteById(long linkId) {
        Link removed = linksById.remove(linkId);
        if (removed != null) {
            linkIdsByUrl.remove(removed.getUrl());
        }
    }
}
