package backend.academy.linktracker.scrapper.repository;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryTelegramChatRepository implements TelegramChatRepository {

    private final Set<Long> chatIds = ConcurrentHashMap.newKeySet();

    @Override
    public void save(long chatId) {
        chatIds.add(chatId);
    }

    @Override
    public void delete(long chatId) {
        chatIds.remove(chatId);
    }

    @Override
    public boolean exists(long chatId) {
        return chatIds.contains(chatId);
    }
}
