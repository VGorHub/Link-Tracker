package backend.academy.linktracker.scrapper.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.configuration.persistence.PersistenceAccessType;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(properties = "app.database.access-type=" + PersistenceAccessType.SQL)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SqlRepositoryIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TelegramChatRepository telegramChatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void shouldStoreChatLinkSubscriptionAndTagsInDatabase() {
        TelegramChat chat = telegramChatRepository.save(new TelegramChat(123L, ChatChannel.TELEGRAM));
        Link link = linkRepository.save(new Link(0L, "https://github.com/test/repo", LinkSource.GITHUB, null, null));

        Subscription subscription =
                subscriptionRepository.save(new Subscription(chat.getId(), link.getId(), List.of("java", "backend")));

        assertTrue(telegramChatRepository.findById(123L).isPresent());
        assertTrue(linkRepository.findByUrl("https://github.com/test/repo").isPresent());
        assertTrue(
                subscriptionRepository.findByChatIdAndLinkId(123L, link.getId()).isPresent());
        List<TrackedLink> trackedLinks = subscriptionRepository.findTrackedLinksByChatId(123L);
        assertEquals(1, trackedLinks.size());
        assertEquals("https://github.com/test/repo", trackedLinks.getFirst().url());
        assertEquals(List.of("backend", "java"), trackedLinks.getFirst().tags());
        assertEquals(
                List.of("backend", "java"),
                subscription.getTags().stream().sorted().toList());
        assertEquals(1L, countRows("telegram_chat"));
        assertEquals(1L, countRows("link"));
        assertEquals(1L, countRows("subscription"));
        assertEquals(2L, countRows("subscription_tag"));
    }

    @Test
    void shouldRemoveSubscriptionAndCascadeDeleteTags() {
        telegramChatRepository.save(new TelegramChat(123L, ChatChannel.TELEGRAM));
        Link link = linkRepository.save(
                new Link(0L, "https://stackoverflow.com/questions/1", LinkSource.STACKOVERFLOW, null, null));
        subscriptionRepository.save(new Subscription(123L, link.getId(), List.of("orm", "sql")));

        subscriptionRepository.deleteByChatIdAndLinkId(123L, link.getId());

        assertTrue(
                subscriptionRepository.findByChatIdAndLinkId(123L, link.getId()).isEmpty());
        assertEquals(0L, countRows("subscription"));
        assertEquals(0L, countRows("subscription_tag"));
    }

    @Test
    void shouldFailOnDuplicateLinkAndDuplicateSubscription() {
        telegramChatRepository.save(new TelegramChat(123L, ChatChannel.TELEGRAM));
        Link link =
                linkRepository.save(new Link(0L, "https://github.com/test/duplicate", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(123L, link.getId(), List.of("java")));
        Link duplicateLink = new Link(0L, "https://github.com/test/duplicate", LinkSource.GITHUB, null, null);
        Subscription duplicateSubscription = new Subscription(123L, link.getId(), List.of("java"));

        assertThrows(DataIntegrityViolationException.class, () -> linkRepository.save(duplicateLink));

        assertThrows(DataIntegrityViolationException.class, () -> subscriptionRepository.save(duplicateSubscription));
    }

    @Test
    void shouldStoreChannelAndFindChatsByLinkId() {
        telegramChatRepository.save(new TelegramChat(777L, ChatChannel.MAX));
        Link link = linkRepository.save(new Link(0L, "https://github.com/test/channel", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(777L, link.getId(), List.of()));

        TelegramChat stored = telegramChatRepository.findById(777L).orElseThrow();
        assertEquals(ChatChannel.MAX, stored.getChannel());

        List<TelegramChat> chats = subscriptionRepository.findChatsByLinkId(link.getId());
        assertEquals(1, chats.size());
        assertEquals(777L, chats.getFirst().getId());
        assertEquals(ChatChannel.MAX, chats.getFirst().getChannel());
    }

    @Test
    void shouldFailWhenUpdatingMissingLink() {
        Link missingLink = new Link(999L, "https://github.com/test/missing", LinkSource.GITHUB, null, null);

        assertThrows(LinkNotFoundException.class, () -> linkRepository.save(missingLink));
    }
}
