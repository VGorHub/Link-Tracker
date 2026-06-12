package backend.academy.linktracker.scrapper.repository.memory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryRepositoriesTest {

    private InMemoryLinkRepository linkRepository;
    private InMemoryTelegramChatRepository telegramChatRepository;
    private InMemorySubscriptionRepository subscriptionRepository;

    @BeforeEach
    void setUp() {
        linkRepository = new InMemoryLinkRepository();
        telegramChatRepository = new InMemoryTelegramChatRepository();
        subscriptionRepository = new InMemorySubscriptionRepository(linkRepository, telegramChatRepository);
    }

    @Test
    void shouldSaveAndFindChat() {
        telegramChatRepository.save(new TelegramChat(1L, ChatChannel.MAX));

        assertTrue(telegramChatRepository.existsById(1L));
        assertEquals(
                ChatChannel.MAX,
                telegramChatRepository.findById(1L).orElseThrow().getChannel());

        telegramChatRepository.deleteById(1L);

        assertTrue(telegramChatRepository.findById(1L).isEmpty());
    }

    @Test
    void shouldSaveAndFindLinkByIdAndUrl() {
        Link link = new Link(1L, "https://github.com/owner/repo", LinkSource.GITHUB, null, null);
        linkRepository.save(link);

        assertEquals(1, linkRepository.findAll().size());
        assertTrue(linkRepository.findById(1L).isPresent());
        assertTrue(linkRepository.findByUrl("https://github.com/owner/repo").isPresent());
        assertTrue(linkRepository.findByUrl("https://github.com/other/repo").isEmpty());

        linkRepository.deleteById(1L);

        assertTrue(linkRepository.findById(1L).isEmpty());
        assertTrue(linkRepository.findByUrl("https://github.com/owner/repo").isEmpty());
    }

    @Test
    void shouldClaimNextBatchOrderedByLastCheckedAt() {
        Link neverChecked = new Link(1L, "https://github.com/owner/first", LinkSource.GITHUB, null, null);
        Link checkedLongAgo = new Link(
                2L, "https://github.com/owner/second", LinkSource.GITHUB, null, Instant.parse("2026-01-01T00:00:00Z"));
        Link checkedRecently = new Link(
                3L, "https://github.com/owner/third", LinkSource.GITHUB, null, Instant.parse("2026-06-01T00:00:00Z"));
        linkRepository.save(checkedRecently);
        linkRepository.save(checkedLongAgo);
        linkRepository.save(neverChecked);

        List<Link> batch = linkRepository.claimNextBatch(2, Instant.parse("2026-12-31T00:00:00Z"));

        assertEquals(List.of(1L, 2L), batch.stream().map(Link::getId).toList());
    }

    @Test
    void shouldManageSubscriptionsAndTrackedLinks() {
        telegramChatRepository.save(new TelegramChat(1L, ChatChannel.TELEGRAM));
        telegramChatRepository.save(new TelegramChat(2L, ChatChannel.MAX));
        Link link = linkRepository.save(new Link(10L, "https://github.com/owner/repo", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(1L, link.getId(), List.of("java")));
        subscriptionRepository.save(new Subscription(2L, link.getId(), List.of()));

        assertTrue(subscriptionRepository.findByChatIdAndLinkId(1L, 10L).isPresent());
        assertEquals(1, subscriptionRepository.findAllByChatId(1L).size());
        assertEquals(2, subscriptionRepository.findAllByLinkId(10L).size());
        assertEquals(
                List.of(1L, 2L),
                subscriptionRepository.findChatIdsByLinkId(10L).stream()
                        .sorted()
                        .toList());

        List<TelegramChat> chats = subscriptionRepository.findChatsByLinkId(10L);
        assertEquals(2, chats.size());
        assertEquals(
                ChatChannel.MAX,
                chats.stream()
                        .filter(chat -> chat.getId() == 2L)
                        .findFirst()
                        .orElseThrow()
                        .getChannel());

        List<TrackedLink> trackedLinks = subscriptionRepository.findTrackedLinksByChatId(1L);
        assertEquals(1, trackedLinks.size());
        assertEquals("https://github.com/owner/repo", trackedLinks.getFirst().url());
    }

    @Test
    void shouldDeleteSubscriptionsByChatAndByLink() {
        telegramChatRepository.save(new TelegramChat(1L, ChatChannel.TELEGRAM));
        Link first = linkRepository.save(new Link(10L, "https://github.com/owner/one", LinkSource.GITHUB, null, null));
        Link second = linkRepository.save(new Link(20L, "https://github.com/owner/two", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(1L, first.getId(), List.of()));
        subscriptionRepository.save(new Subscription(1L, second.getId(), List.of()));

        subscriptionRepository.deleteByChatIdAndLinkId(1L, 10L);
        assertTrue(subscriptionRepository.findByChatIdAndLinkId(1L, 10L).isEmpty());

        subscriptionRepository.deleteAllByChatId(1L);
        assertTrue(subscriptionRepository.findAllByChatId(1L).isEmpty());

        subscriptionRepository.save(new Subscription(1L, second.getId(), List.of()));
        subscriptionRepository.deleteAllByLinkId(20L);
        assertTrue(subscriptionRepository.findAllByLinkId(20L).isEmpty());
    }
}
