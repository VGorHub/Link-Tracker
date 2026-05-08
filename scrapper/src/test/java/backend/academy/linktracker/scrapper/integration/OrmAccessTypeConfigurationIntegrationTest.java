package backend.academy.linktracker.scrapper.integration;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import backend.academy.linktracker.scrapper.configuration.persistence.PersistenceAccessType;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.TelegramChatRepository;
import backend.academy.linktracker.scrapper.repository.orm.OrmLinkRepository;
import backend.academy.linktracker.scrapper.repository.orm.OrmSubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.orm.OrmTelegramChatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(properties = "app.database.access-type=" + PersistenceAccessType.ORM)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class OrmAccessTypeConfigurationIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private TelegramChatRepository telegramChatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Test
    void shouldActivateOrmRepositories() {
        assertInstanceOf(OrmTelegramChatRepository.class, telegramChatRepository);
        assertInstanceOf(OrmLinkRepository.class, linkRepository);
        assertInstanceOf(OrmSubscriptionRepository.class, subscriptionRepository);
    }
}
