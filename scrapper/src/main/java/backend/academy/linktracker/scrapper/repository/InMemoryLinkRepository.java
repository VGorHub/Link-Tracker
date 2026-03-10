package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements LinkRepository {

    private final Map<Long, List<TrackedLink>> storage = new ConcurrentHashMap<>();

    @Override
    public List<TrackedLink> findAll() {
        Map<Long, TrackedLink> uniqueLinks = new LinkedHashMap<>();

        for (List<TrackedLink> trackedLinks : storage.values()) {
            for (TrackedLink trackedLink : trackedLinks) {
                uniqueLinks.putIfAbsent(trackedLink.getId(), trackedLink);
            }
        }

        return new ArrayList<>(uniqueLinks.values());
    }

    @Override
    public List<TrackedLink> findAllByChatId(long chatId) {
        return new ArrayList<>(storage.getOrDefault(chatId, List.of()));
    }

    @Override
    public Optional<TrackedLink> findByChatIdAndUrl(long chatId, String url) {
        return storage.getOrDefault(chatId, List.of()).stream()
                .filter(link -> link.getUrl().equals(url))
                .findFirst();
    }

    @Override
    public TrackedLink save(long chatId, TrackedLink trackedLink) {
        storage.computeIfAbsent(chatId, ignored -> new ArrayList<>()).add(trackedLink);
        return trackedLink;
    }

    @Override
    public Optional<TrackedLink> remove(long chatId, String url) {
        List<TrackedLink> links = storage.get(chatId);

        if (links == null || links.isEmpty()) {
            return Optional.empty();
        }

        for (TrackedLink link : new ArrayList<>(links)) {
            if (link.getUrl().equals(url)) {
                links.remove(link);

                if (links.isEmpty()) {
                    storage.remove(chatId);
                }

                return Optional.of(link);
            }
        }

        return Optional.empty();
    }

    @Override
    public void update(TrackedLink trackedLink) {
        for (List<TrackedLink> trackedLinks : storage.values()) {
            for (int i = 0; i < trackedLinks.size(); i++) {
                if (trackedLinks.get(i).getId() == trackedLink.getId()) {
                    trackedLinks.set(i, trackedLink);
                    return;
                }
            }
        }
    }

    @Override
    public void deleteAllByChatId(long chatId) {
        storage.remove(chatId);
    }
}
