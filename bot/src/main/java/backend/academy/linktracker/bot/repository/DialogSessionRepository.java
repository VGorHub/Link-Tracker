package backend.academy.linktracker.bot.repository;

import backend.academy.linktracker.bot.model.DialogSession;
import java.util.Optional;

public interface DialogSessionRepository {

    Optional<DialogSession> findByChatId(long chatId);

    void save(DialogSession session);

    void deleteByChatId(long chatId);

    boolean existsByChatId(long chatId);
}
