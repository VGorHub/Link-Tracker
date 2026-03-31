package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private TelegramChatService telegramChatService;

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private LinkCheckerService linkCheckerService;

    @InjectMocks
    private LinkService service;

    @Test
    void shouldReturnAllLinksForChat() {
        Link firstLink = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, null, null);
        Link secondLink = new Link(2L, "https://stackoverflow.com/questions/1", LinkSource.STACKOVERFLOW, null, null);
        doNothing().when(telegramChatService).validateRegistered(1L);
        when(subscriptionRepository.findAllByChatId(1L))
                .thenReturn(List.of(
                        new Subscription(1L, 1L, List.of("java")),
                        new Subscription(1L, 2L, List.of("backend"))));
        when(linkRepository.findById(1L)).thenReturn(Optional.of(firstLink));
        when(linkRepository.findById(2L)).thenReturn(Optional.of(secondLink));

        ListLinksResponse response = service.getAllLinks(1L);

        assertEquals(2, response.getSize());
        assertEquals(List.of("java"), response.getLinks().getFirst().getTags());
        assertEquals(List.of("backend"), response.getLinks().get(1).getTags());
    }

    @Test
    void shouldFilterLinksByTag() {
        Link firstLink = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, null, null);
        Link secondLink = new Link(2L, "https://stackoverflow.com/questions/1", LinkSource.STACKOVERFLOW, null, null);
        doNothing().when(telegramChatService).validateRegistered(1L);
        when(subscriptionRepository.findAllByChatId(1L))
                .thenReturn(List.of(
                        new Subscription(1L, 1L, List.of("java")),
                        new Subscription(1L, 2L, List.of("backend"))));
        when(linkRepository.findById(1L)).thenReturn(Optional.of(firstLink));
        when(linkRepository.findById(2L)).thenReturn(Optional.of(secondLink));

        ListLinksResponse response = service.getAllLinks(1L, "java");

        assertEquals(1, response.getSize());
        assertEquals("https://github.com/test-owner/test-repo", response.getLinks().getFirst().getUrl());
        assertEquals(List.of("java"), response.getLinks().getFirst().getTags());
    }

    @Test
    void shouldAddNewLinkAndNormalizeTags() {
        String url = "https://github.com/test-owner/test-repo";
        Link preparedLink = new Link(1L, url, LinkSource.GITHUB, null, null);
        doNothing().when(telegramChatService).validateRegistered(1L);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.empty());
        when(linkCheckerService.prepareNewLink(1L, url)).thenReturn(preparedLink);
        when(linkRepository.save(preparedLink)).thenReturn(preparedLink);
        when(linkRepository.findById(1L)).thenReturn(Optional.of(preparedLink));
        when(subscriptionRepository.save(any(Subscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LinkResponse response = service.addLink(1L, new AddLinkRequest(url).tags(List.of(" java ", "", "sdk", "java")));

        ArgumentCaptor<Subscription> subscriptionCaptor = ArgumentCaptor.forClass(Subscription.class);
        verify(subscriptionRepository).save(subscriptionCaptor.capture());
        assertEquals(1L, response.getId());
        assertEquals(url, response.getUrl());
        assertEquals(List.of("java", "sdk"), response.getTags());
        assertEquals(1L, subscriptionCaptor.getValue().getChatId());
        assertEquals(1L, subscriptionCaptor.getValue().getLinkId());
        assertEquals(List.of("java", "sdk"), subscriptionCaptor.getValue().getTags());
    }

    @Test
    void shouldRejectDuplicateSubscriptionForSameChat() {
        String url = "https://github.com/test-owner/test-repo";
        Link existingLink = new Link(7L, url, LinkSource.GITHUB, null, null);
        AddLinkRequest request = new AddLinkRequest(url).tags(List.of("java"));
        doNothing().when(telegramChatService).validateRegistered(1L);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.of(existingLink));
        when(subscriptionRepository.findByChatIdAndLinkId(1L, 7L))
                .thenReturn(Optional.of(new Subscription(1L, 7L, List.of("java"))));

        assertThrows(LinkAlreadyExistsException.class, () -> service.addLink(1L, request));

        verify(linkCheckerService, never()).prepareNewLink(any(Long.class), any(String.class));
        verify(subscriptionRepository, never()).save(any(Subscription.class));
    }

    @Test
    void shouldReuseExistingLinkForAnotherChat() {
        String url = "https://github.com/test-owner/test-repo";
        Link existingLink = new Link(7L, url, LinkSource.GITHUB, null, null);
        doNothing().when(telegramChatService).validateRegistered(2L);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.of(existingLink));
        when(linkRepository.findById(7L)).thenReturn(Optional.of(existingLink));
        when(subscriptionRepository.findByChatIdAndLinkId(2L, 7L)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LinkResponse response = service.addLink(2L, new AddLinkRequest(url).tags(List.of("java")));

        ArgumentCaptor<Subscription> subscriptionCaptor = ArgumentCaptor.forClass(Subscription.class);
        verify(subscriptionRepository).save(subscriptionCaptor.capture());
        verify(linkCheckerService, never()).prepareNewLink(any(Long.class), any(String.class));
        assertEquals(7L, response.getId());
        assertEquals(2L, subscriptionCaptor.getValue().getChatId());
        assertEquals(7L, subscriptionCaptor.getValue().getLinkId());
    }

    @Test
    void shouldRemoveSubscriptionAndDeleteLinkWhenItBecomesOrphaned() {
        String url = "https://github.com/test-owner/test-repo";
        Link existingLink = new Link(7L, url, LinkSource.GITHUB, null, null);
        Subscription existingSubscription = new Subscription(1L, 7L, List.of("java"));
        doNothing().when(telegramChatService).validateRegistered(1L);
        when(linkRepository.findByUrl(url)).thenReturn(Optional.of(existingLink));
        when(subscriptionRepository.findByChatIdAndLinkId(1L, 7L)).thenReturn(Optional.of(existingSubscription));
        when(subscriptionRepository.findAllByLinkId(7L)).thenReturn(List.of());

        LinkResponse response = service.removeLink(1L, new RemoveLinkRequest(url));

        verify(subscriptionRepository).deleteByChatIdAndLinkId(1L, 7L);
        verify(linkRepository).deleteById(7L);
        assertEquals(url, response.getUrl());
        assertEquals(List.of("java"), response.getTags());
    }
}
