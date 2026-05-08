package backend.academy.linktracker.scrapper.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.configuration.persistence.PersistenceAccessType;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest(
        properties = {
            "app.database.access-type=" + PersistenceAccessType.SQL,
            "app.bot.base-url=http://localhost:8080",
            "app.github.token=test-token",
            "app.stackoverflow.key=test-key",
            "app.stackoverflow.access-token=test-access-token",
            "spring.task.scheduling.enabled=false"
        })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class MigrationIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void shouldStartWithCleanDatabaseAndApplyLiquibaseMigrations() {
        assertNotNull(dataSource);

        Integer changelogEntries = jdbcTemplate.queryForObject("select count(*) from databasechangelog", Integer.class);
        assertTrue(changelogEntries != null && changelogEntries > 0);

        assertEquals(0L, countRows("telegram_chat"));
        assertEquals(0L, countRows("link"));
        assertEquals(0L, countRows("subscription"));
        assertEquals(0L, countRows("subscription_tag"));
    }
}
