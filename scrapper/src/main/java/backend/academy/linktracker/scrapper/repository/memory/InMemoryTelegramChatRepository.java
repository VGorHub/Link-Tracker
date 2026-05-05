package backend.academy.linktracker.scrapper.repository.memory;

import backend.academy.linktracker.scrapper.configuration.persistence.ConditionalOnInMemoryAccess;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import org.springframework.stereotype.Repository;

@Repository
@ConditionalOnInMemoryAccess
public class InMemoryTelegramChatRepository implements TelegramChatRepository {

    private final Map<Long, TelegramChat> chats = new ConcurrentHashMap<>();

    @Override
    public TelegramChat save(TelegramChat telegramChat) {
        chats.put(telegramChat.getId(), telegramChat);
        return telegramChat;
    }

    @Override
    public void deleteById(long chatId) {
        chats.remove(chatId);
    }

    @Override
    public boolean existsById(long chatId) {
        return chats.containsKey(chatId);
    }

    @Override
    public Optional<TelegramChat> findById(long chatId) {
        return Optional.ofNullable(chats.get(chatId));
    }
}
