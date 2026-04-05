package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnInMemoryAccess;
import backend.academy.linktracker.scrapper.model.Link;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnInMemoryAccess
public class InMemoryLinkRepository implements LinkRepository {

    private final Map<Long, Link> linksById = new ConcurrentHashMap<>();
    private final Map<String, Long> linkIdsByUrl = new ConcurrentHashMap<>();

    @Override
    public List<Link> findAll() {
        return new ArrayList<>(linksById.values());
    }

    @Override
    public List<Link> claimNextBatch(int limit) {
        return linksById.values().stream()
                .sorted((left, right) -> {
                    if (left.getLastCheckedAt() == null && right.getLastCheckedAt() == null) {
                        return Long.compare(left.getId(), right.getId());
                    }
                    if (left.getLastCheckedAt() == null) {
                        return -1;
                    }
                    if (right.getLastCheckedAt() == null) {
                        return 1;
                    }

                    int compareCheckedAt = left.getLastCheckedAt().compareTo(right.getLastCheckedAt());
                    if (compareCheckedAt != 0) {
                        return compareCheckedAt;
                    }

                    return Long.compare(left.getId(), right.getId());
                })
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
