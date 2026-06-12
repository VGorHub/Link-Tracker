package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.RawLinkUpdate;
import backend.academy.linktracker.api.dto.UpdateRecipient;
import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@ExtendWith(MockitoExtension.class)
class LinkUpdateNotificationServiceTest {

    private static final String URL = "https://github.com/test-owner/test-repo";
    private static final String AUTHOR = "Vladimir";

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private RawLinkUpdateProducer rawLinkUpdateProducer;

    @InjectMocks
    private LinkUpdateNotificationService service;

    @AfterEach
    void tearDown() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldSkipNotificationWhenNoSubscribers() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, null, null);
        when(subscriptionRepository.findChatsByLinkId(1L)).thenReturn(List.of());

        service.notifyAboutUpdate(link, "updated", AUTHOR);

        verify(rawLinkUpdateProducer, never()).send(any(RawLinkUpdate.class));
    }

    @Test
    void shouldSendOnlyAfterTransactionCommit() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, null, null);
        when(subscriptionRepository.findChatsByLinkId(1L))
                .thenReturn(List.of(new TelegramChat(10L, ChatChannel.TELEGRAM)));
        TransactionSynchronizationManager.initSynchronization();

        service.notifyAboutUpdate(link, "repository updated", AUTHOR);

        verify(rawLinkUpdateProducer, never()).send(any(RawLinkUpdate.class));

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);

        verify(rawLinkUpdateProducer).send(any(RawLinkUpdate.class));
    }

    @Test
    void shouldSendUpdateWithAllSubscribedChats() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, null, null);
        when(subscriptionRepository.findChatsByLinkId(1L))
                .thenReturn(
                        List.of(new TelegramChat(20L, ChatChannel.MAX), new TelegramChat(10L, ChatChannel.TELEGRAM)));

        service.notifyAboutUpdate(link, "repository updated", AUTHOR);

        ArgumentCaptor<RawLinkUpdate> requestCaptor = ArgumentCaptor.forClass(RawLinkUpdate.class);
        verify(rawLinkUpdateProducer).send(requestCaptor.capture());
        RawLinkUpdate update = requestCaptor.getValue();
        assertEquals(1L, update.getId());
        assertEquals(URL, update.getUrl());
        assertEquals("repository updated", update.getDescription());
        assertEquals(AUTHOR, update.getAuthor());
        assertEquals(
                List.of(10L, 20L),
                update.getTgChatIds().stream().sorted(Comparator.naturalOrder()).toList());
        assertEquals(
                List.of(
                        new UpdateRecipient(backend.academy.linktracker.api.dto.ChatChannel.MAX, 20L),
                        new UpdateRecipient(backend.academy.linktracker.api.dto.ChatChannel.TELEGRAM, 10L)),
                update.getRecipients());
    }
}
