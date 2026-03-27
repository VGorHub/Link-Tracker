package backend.academy.linktracker.bot.repository;

import backend.academy.linktracker.bot.model.DialogSession;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryDialogSessionRepository implements DialogSessionRepository {

    private final Map<Long, DialogSession> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<DialogSession> findByChatId(long chatId) {
        return Optional.ofNullable(storage.get(chatId));
    }

    @Override
    public void save(DialogSession session) {
        storage.put(session.getChatId(), session);
    }

    @Override
    public void deleteByChatId(long chatId) {
        storage.remove(chatId);
    }

    @Override
    public boolean existsByChatId(long chatId) {
        return storage.containsKey(chatId);
    }
}
