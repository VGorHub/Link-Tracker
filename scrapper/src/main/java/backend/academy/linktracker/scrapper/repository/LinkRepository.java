package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {

    List<TrackedLink> findAll();

    List<TrackedLink> findAllByChatId(long chatId);

    Optional<TrackedLink> findByChatIdAndUrl(long chatId, String url);

    TrackedLink save(long chatId, TrackedLink trackedLink);

    Optional<TrackedLink> remove(long chatId, String url);

    void update(TrackedLink trackedLink);

    void deleteAllByChatId(long chatId);
}
