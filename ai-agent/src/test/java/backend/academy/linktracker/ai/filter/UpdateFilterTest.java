package backend.academy.linktracker.ai.filter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateFilterTest {

    private static final String VALID_DESCRIPTION = "Репозиторий получил новый релизный тег";

    private UpdateFilter filter;

    @BeforeEach
    void setUp() {
        AiAgentProperties properties = new AiAgentProperties();
        properties.getFiltering().setStopWords(List.of("spam", "ads", "promo"));
        properties.getFiltering().setExcludedAuthors(List.of("bot-user"));
        properties.getFiltering().setMinLength(20);
        filter = new UpdateFilter(properties);
    }

    @Test
    void shouldRejectUpdateWithStopWord() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Зацени spam предложение прямо сейчас", "Vladimir", List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateFromExcludedAuthor() {
        RawLinkUpdate update = new RawLinkUpdate(1L, VALID_DESCRIPTION, "bot-user", List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateShorterThanMinLength() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "коротко", "Vladimir", List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldAcceptValidUpdate() {
        RawLinkUpdate update = new RawLinkUpdate(1L, VALID_DESCRIPTION, "Vladimir", List.of(1L));

        assertTrue(filter.accept(update));
    }
}
