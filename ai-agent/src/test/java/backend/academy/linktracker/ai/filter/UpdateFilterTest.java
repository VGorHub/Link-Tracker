package backend.academy.linktracker.ai.filter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.api.dto.RawLinkUpdate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateFilterTest {

    private static final String VALID_DESCRIPTION = "Репозиторий получил новый релизный тег";
    private static final String URL = "https://github.com/test-owner/test-repo";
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
        RawLinkUpdate update =
                new RawLinkUpdate(1L, URL, "Зацени spam предложение прямо сейчас", List.of(1L)).author(AUTHOR);

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateFromExcludedAuthor() {
        RawLinkUpdate update = new RawLinkUpdate(1L, URL, VALID_DESCRIPTION, List.of(1L)).author(EXCLUDED_AUTHOR);

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldRejectUpdateShorterThanMinLength() {
        RawLinkUpdate update = new RawLinkUpdate(1L, URL, "коротко", List.of(1L)).author(AUTHOR);

        assertFalse(filter.accept(update));
    }

    @Test
    void shouldAcceptValidUpdate() {
        RawLinkUpdate update = new RawLinkUpdate(1L, URL, VALID_DESCRIPTION, List.of(1L)).author(AUTHOR);

        assertTrue(filter.accept(update));
    }
}
