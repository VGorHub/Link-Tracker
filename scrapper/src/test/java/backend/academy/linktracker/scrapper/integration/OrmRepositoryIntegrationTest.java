package backend.academy.linktracker.scrapper.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.configuration.persistence.PersistenceAccessType;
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

@SpringBootTest(properties = "app.database.access-type=" + PersistenceAccessType.ORM)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class OrmRepositoryIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TelegramChatRepository telegramChatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void shouldStoreChatLinkSubscriptionAndTagsInDatabase() {
        TelegramChat chat = telegramChatRepository.save(new TelegramChat(456L, ChatChannel.TELEGRAM));
        Link link =
                linkRepository.save(new Link(0L, "https://github.com/test/orm-repo", LinkSource.GITHUB, null, null));

        Subscription subscription =
                subscriptionRepository.save(new Subscription(chat.getId(), link.getId(), List.of("jpa", "hibernate")));

        assertTrue(telegramChatRepository.findById(456L).isPresent());
        assertTrue(linkRepository.findByUrl("https://github.com/test/orm-repo").isPresent());
        assertTrue(
                subscriptionRepository.findByChatIdAndLinkId(456L, link.getId()).isPresent());
        List<TrackedLink> trackedLinks = subscriptionRepository.findTrackedLinksByChatId(456L);
        assertEquals(1, trackedLinks.size());
        assertEquals("https://github.com/test/orm-repo", trackedLinks.getFirst().url());
        assertEquals(List.of("hibernate", "jpa"), trackedLinks.getFirst().tags());
        assertEquals(
                List.of("hibernate", "jpa"),
                subscription.getTags().stream().sorted().toList());
        assertEquals(1L, countRows("telegram_chat"));
        assertEquals(1L, countRows("link"));
        assertEquals(1L, countRows("subscription"));
        assertEquals(2L, countRows("subscription_tag"));
    }

    @Test
    void shouldRemoveSubscriptionAndCascadeDeleteTags() {
        telegramChatRepository.save(new TelegramChat(456L, ChatChannel.TELEGRAM));
        Link link = linkRepository.save(
                new Link(0L, "https://stackoverflow.com/questions/456", LinkSource.STACKOVERFLOW, null, null));
        subscriptionRepository.save(new Subscription(456L, link.getId(), List.of("jpa", "tags")));

        subscriptionRepository.deleteByChatIdAndLinkId(456L, link.getId());

        assertTrue(
                subscriptionRepository.findByChatIdAndLinkId(456L, link.getId()).isEmpty());
        assertEquals(0L, countRows("subscription"));
        assertEquals(0L, countRows("subscription_tag"));
    }

    @Test
    void shouldFailOnDuplicateLinkAndDuplicateSubscription() {
        telegramChatRepository.save(new TelegramChat(456L, ChatChannel.TELEGRAM));
        Link link = linkRepository.save(
                new Link(0L, "https://github.com/test/orm-duplicate", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(456L, link.getId(), List.of("orm")));
        Link duplicateLink = new Link(0L, "https://github.com/test/orm-duplicate", LinkSource.GITHUB, null, null);
        Subscription duplicateSubscription = new Subscription(456L, link.getId(), List.of("orm"));

        assertThrows(DataIntegrityViolationException.class, () -> linkRepository.save(duplicateLink));

        assertThrows(DataIntegrityViolationException.class, () -> subscriptionRepository.save(duplicateSubscription));
    }

    @Test
    void shouldStoreChannelAndFindChatsByLinkId() {
        telegramChatRepository.save(new TelegramChat(888L, ChatChannel.MAX));
        Link link =
                linkRepository.save(new Link(0L, "https://github.com/test/orm-channel", LinkSource.GITHUB, null, null));
        subscriptionRepository.save(new Subscription(888L, link.getId(), List.of()));

        TelegramChat stored = telegramChatRepository.findById(888L).orElseThrow();
        assertEquals(ChatChannel.MAX, stored.getChannel());

        List<TelegramChat> chats = subscriptionRepository.findChatsByLinkId(link.getId());
        assertEquals(1, chats.size());
        assertEquals(888L, chats.getFirst().getId());
        assertEquals(ChatChannel.MAX, chats.getFirst().getChannel());
    }
}
