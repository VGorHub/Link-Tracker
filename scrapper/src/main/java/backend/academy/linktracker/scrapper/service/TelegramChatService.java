package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyRegisteredException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelegramChatService {

    private final TelegramChatRepository telegramChatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    public void register(long chatId) {
        if (telegramChatRepository.existsById(chatId)) {
            throw new ChatAlreadyRegisteredException(chatId);
        }

        telegramChatRepository.save(new TelegramChat(chatId));
    }

    public void delete(long chatId) {
        if (!telegramChatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        subscriptionRepository.deleteAllByChatId(chatId);
        linkRepository.findAll().stream()
                .filter(link ->
                        subscriptionRepository.findAllByLinkId(link.getId()).isEmpty())
                .forEach(link -> linkRepository.deleteById(link.getId()));
        telegramChatRepository.deleteById(chatId);
    }

    public void validateRegistered(long chatId) {
        if (!telegramChatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
}
