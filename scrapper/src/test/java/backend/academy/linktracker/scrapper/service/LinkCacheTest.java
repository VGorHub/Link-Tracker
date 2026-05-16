package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.configuration.cache.CacheNames;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
        classes = {LinkService.class, TelegramChatService.class, LinkCacheTest.CacheTestConfig.class},
        properties = "spring.cache.type=simple")
class LinkCacheTest {

    @Autowired
    private LinkService linkService;

    @Autowired
    private TelegramChatService telegramChatService;

    @Autowired
    private CacheManager cacheManager;

    @MockitoBean
    private TelegramChatRepository telegramChatRepository;

    @MockitoBean
    private LinkRepository linkRepository;

    @MockitoBean
    private SubscriptionRepository subscriptionRepository;

    @MockitoBean
    private LinkCheckerService linkCheckerService;

    @BeforeEach
    void setUp() {
        reset(telegramChatRepository, linkRepository, subscriptionRepository, linkCheckerService);
        Objects.requireNonNull(cacheManager.getCache(CacheNames.LINKS_BY_CHAT)).clear();
    }

    @Test
    void shouldCacheFullLinkListByChatId() {
        when(telegramChatRepository.existsById(1L)).thenReturn(true);
        when(subscriptionRepository.findTrackedLinksByChatId(1L))
                .thenReturn(List.of(new TrackedLink(10L, "https://github.com/test-owner/test-repo", List.of("java"))));

        ListLinksResponse firstResponse = linkService.getAllLinks(1L, null);
        ListLinksResponse secondResponse = linkService.getAllLinks(1L, null);

        assertEquals(1, firstResponse.getSize());
        assertEquals(firstResponse, secondResponse);
        verify(subscriptionRepository, times(1)).findTrackedLinksByChatId(1L);
    }

    @Test
    void shouldNotCacheTaggedLinkList() {
        when(telegramChatRepository.existsById(1L)).thenReturn(true);
        when(subscriptionRepository.findTrackedLinksByChatId(1L))
                .thenReturn(List.of(
                        new TrackedLink(10L, "https://github.com/test-owner/test-repo", List.of("java")),
                        new TrackedLink(20L, "https://stackoverflow.com/questions/1", List.of("backend"))));

        ListLinksResponse firstResponse = linkService.getAllLinks(1L, "java");
        ListLinksResponse secondResponse = linkService.getAllLinks(1L, "java");

        assertEquals(1, firstResponse.getSize());
        assertEquals(firstResponse, secondResponse);
        verify(subscriptionRepository, times(2)).findTrackedLinksByChatId(1L);
    }

    @Test
    void shouldEvictCachedLinkListWhenLinkIsAdded() {
        String newUrl = "https://github.com/test-owner/new-repo";
        Link newLink = new Link(20L, newUrl, LinkSource.GITHUB, null, null);

        when(telegramChatRepository.existsById(1L)).thenReturn(true);
        when(subscriptionRepository.findTrackedLinksByChatId(1L))
                .thenReturn(List.of(new TrackedLink(10L, "https://github.com/test-owner/old-repo", List.of("java"))))
                .thenReturn(List.of(
                        new TrackedLink(10L, "https://github.com/test-owner/old-repo", List.of("java")),
                        new TrackedLink(20L, newUrl, List.of("backend"))));
        when(linkRepository.findByUrl(newUrl)).thenReturn(Optional.empty());
        when(linkCheckerService.prepareNewLink(newUrl)).thenReturn(newLink);
        when(linkRepository.save(newLink)).thenReturn(newLink);
        when(subscriptionRepository.findByChatIdAndLinkId(1L, 20L)).thenReturn(Optional.empty());
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ListLinksResponse cachedResponse = linkService.getAllLinks(1L, null);

        linkService.addLink(1L, new AddLinkRequest(newUrl).tags(List.of("backend")));
        ListLinksResponse responseAfterAdd = linkService.getAllLinks(1L, null);

        assertEquals(1, cachedResponse.getSize());
        assertEquals(2, responseAfterAdd.getSize());
        verify(subscriptionRepository, times(2)).findTrackedLinksByChatId(1L);
    }

    @Test
    void shouldEvictCachedLinkListWhenChatIsDeleted() {
        when(telegramChatRepository.existsById(1L)).thenReturn(true);
        when(subscriptionRepository.findTrackedLinksByChatId(1L))
                .thenReturn(List.of(new TrackedLink(10L, "https://github.com/test-owner/test-repo", List.of("java"))))
                .thenReturn(List.of());
        when(subscriptionRepository.findAllByChatId(1L)).thenReturn(List.of());

        ListLinksResponse cachedResponse = linkService.getAllLinks(1L, null);

        telegramChatService.delete(1L);
        ListLinksResponse responseAfterDelete = linkService.getAllLinks(1L, null);

        assertEquals(1, cachedResponse.getSize());
        assertEquals(0, responseAfterDelete.getSize());
        verify(subscriptionRepository, times(2)).findTrackedLinksByChatId(1L);
    }

    @TestConfiguration
    @EnableCaching
    static class CacheTestConfig {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(CacheNames.LINKS_BY_CHAT);
        }
    }
}
