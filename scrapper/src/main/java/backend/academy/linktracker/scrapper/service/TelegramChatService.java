package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.configuration.cache.CacheNames;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyRegisteredException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TelegramChatService {

    private final TelegramChatRepository telegramChatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    public void register(long chatId, ChatChannel channel) {
        if (telegramChatRepository.existsById(chatId)) {
            throw new ChatAlreadyRegisteredException(chatId);
        }

        telegramChatRepository.save(new TelegramChat(chatId, channel));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.LINKS_BY_CHAT, key = "#chatId")
    public void delete(long chatId) {
        if (!telegramChatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }

        List<Long> affectedLinkIds = subscriptionRepository.findAllByChatId(chatId).stream()
                .map(Subscription::getLinkId)
                .distinct()
                .toList();
        subscriptionRepository.deleteAllByChatId(chatId);
        affectedLinkIds.stream()
                .filter(linkId -> subscriptionRepository.findAllByLinkId(linkId).isEmpty())
                .forEach(linkRepository::deleteById);
        telegramChatRepository.deleteById(chatId);
    }

    public void validateRegistered(long chatId) {
        if (!telegramChatRepository.existsById(chatId)) {
            throw new ChatNotFoundException(chatId);
        }
    }
}
