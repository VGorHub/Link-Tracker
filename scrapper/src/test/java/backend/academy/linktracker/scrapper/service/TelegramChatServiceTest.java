package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.exception.ChatAlreadyRegisteredException;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelegramChatServiceTest {

    @Mock
    private TelegramChatRepository telegramChatRepository;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @InjectMocks
    private TelegramChatService service;

    @Test
    void shouldRegisterChat() {
        when(telegramChatRepository.existsById(123L)).thenReturn(false);

        service.register(123L, ChatChannel.TELEGRAM);

        ArgumentCaptor<TelegramChat> chatCaptor = ArgumentCaptor.forClass(TelegramChat.class);
        verify(telegramChatRepository).save(chatCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(
                123L, chatCaptor.getValue().getId());
    }

    @Test
    void shouldThrowWhenRegisteringExistingChat() {
        when(telegramChatRepository.existsById(123L)).thenReturn(true);

        assertThrows(ChatAlreadyRegisteredException.class, () -> service.register(123L, ChatChannel.TELEGRAM));

        verify(telegramChatRepository, never()).save(any(TelegramChat.class));
    }

    @Test
    void shouldDeleteChatSubscriptionsAndOnlyOrphanLinks() {
        Subscription orphanSubscription = new Subscription(1L, 10L, List.of("orphan"));
        Subscription sharedSubscriptionForDeletedChat = new Subscription(1L, 20L, List.of("shared"));
        Subscription sharedSubscriptionForAnotherChat = new Subscription(2L, 20L, List.of("shared"));

        when(telegramChatRepository.existsById(1L)).thenReturn(true);
        when(subscriptionRepository.findAllByChatId(1L))
                .thenReturn(List.of(orphanSubscription, sharedSubscriptionForDeletedChat));
        when(subscriptionRepository.findAllByLinkId(10L)).thenReturn(List.of());
        when(subscriptionRepository.findAllByLinkId(20L)).thenReturn(List.of(sharedSubscriptionForAnotherChat));

        service.delete(1L);

        verify(subscriptionRepository).deleteAllByChatId(1L);
        verify(linkRepository).deleteById(10L);
        verify(linkRepository, never()).deleteById(20L);
        verify(telegramChatRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingUnknownChat() {
        when(telegramChatRepository.existsById(999L)).thenReturn(false);

        assertThrows(ChatNotFoundException.class, () -> service.delete(999L));

        verify(subscriptionRepository, never()).deleteAllByChatId(any(Long.class));
        verify(linkRepository, never()).findAll();
        verify(telegramChatRepository, never()).deleteById(any(Long.class));
    }
}
