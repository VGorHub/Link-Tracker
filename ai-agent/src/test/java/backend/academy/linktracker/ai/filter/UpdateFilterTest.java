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
    private static final String AUTHOR = "Vladimir";
    private static final String EXCLUDED_AUTHOR = "bot-user";

    private UpdateFilter filter;

    @BeforeEach
    void setUp() {
        AiAgentProperties properties = new AiAgentProperties();
        properties.getFiltering().setStopWords(List.of("spam", "ads", "promo"));
        properties.getFiltering().setExcludedAuthors(List.of(EXCLUDED_AUTHOR));
        properties.getFiltering().setMinLength(20);
        filter = new UpdateFilter(properties);
    }

    @Test
    void shouldRejectUpdateWithStopWord() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "Зацени spam предложение прямо сейчас", AUTHOR, List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateFromExcludedAuthor() {
        RawLinkUpdate update = new RawLinkUpdate(1L, VALID_DESCRIPTION, EXCLUDED_AUTHOR, List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateShorterThanMinLength() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "коротко", AUTHOR, List.of(1L));

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldAcceptValidUpdate() {
        RawLinkUpdate update = new RawLinkUpdate(1L, VALID_DESCRIPTION, AUTHOR, List.of(1L));

        assertTrue(filter.accept(update));
    }
}
