package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateNotificationServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private BotClient botClient;

    @InjectMocks
    private LinkUpdateNotificationService service;

    @Test
    void shouldSkipNotificationWhenNoSubscribers() {
        Link link = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, null, null);
        when(subscriptionRepository.findChatIdsByLinkId(1L)).thenReturn(List.of());

        service.notifyAboutUpdate(link, "updated");

        verify(botClient, never()).sendUpdate(any(LinkUpdateRequest.class));
    }

    @Test
    void shouldSendUpdateWithAllSubscribedChats() {
        Link link = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, null, null);
        when(subscriptionRepository.findChatIdsByLinkId(1L)).thenReturn(List.of(20L, 10L));

        service.notifyAboutUpdate(link, "repository updated");

        ArgumentCaptor<LinkUpdateRequest> requestCaptor = ArgumentCaptor.forClass(LinkUpdateRequest.class);
        verify(botClient).sendUpdate(requestCaptor.capture());
        assertEquals(1L, requestCaptor.getValue().getId());
        assertEquals(
                "https://github.com/test-owner/test-repo",
                requestCaptor.getValue().getUrl());
        assertEquals("repository updated", requestCaptor.getValue().getDescription());
        assertEquals(
                List.of(10L, 20L),
                requestCaptor.getValue().getTgChatIds().stream()
                        .sorted(Comparator.naturalOrder())
                        .toList());
    }
}
