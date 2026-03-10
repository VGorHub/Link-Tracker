package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyRegisteredException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.LinkSubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelegramChatService {

    private final TelegramChatRepository telegramChatRepository;
    private final LinkRepository linkRepository;
    private final LinkSubscriptionRepository linkSubscriptionRepository;

    public void register(long chatId) {
        if (telegramChatRepository.exists(chatId)) {
            throw new ChatAlreadyRegisteredException(chatId);
        }

        telegramChatRepository.save(chatId);
    }

    public void delete(long chatId) {
        if (!telegramChatRepository.exists(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        linkSubscriptionRepository.deleteAllByChatId(chatId);
        linkRepository.deleteAllByChatId(chatId);
        telegramChatRepository.delete(chatId);
    }

    public void validateRegistered(long chatId) {
        if (!telegramChatRepository.exists(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
}
