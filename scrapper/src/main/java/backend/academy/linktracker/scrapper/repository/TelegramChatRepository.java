package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.TelegramChat;
import java.util.Optional;

public interface TelegramChatRepository {

    TelegramChat save(TelegramChat telegramChat);

    void deleteById(long chatId);

    boolean existsById(long chatId);

    Optional<TelegramChat> findById(long chatId);
}
