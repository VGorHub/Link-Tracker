package backend.academy.linktracker.scrapper.service.checker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.TusurClient;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.properties.TusurProperties;
import backend.academy.linktracker.scrapper.service.link.TusurParsedLink;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TusurLinkSourceCheckerTest {

    private static final String NEWS_PATH = "/ru/novosti-i-meropriyatiya/novosti";
    private static final String OLDER_NEWS_PATH = "/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-older-news";
    private static final String FRESH_NEWS_PATH = "/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-fresh-news";

    private static final String PAGE_WITH_OLDER_NEWS = """
            <html><body>
            <a href="/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-older-news">Старая новость</a>
            </body></html>
            """;

    private static final String PAGE_WITH_FRESH_NEWS = """
            <html><body>
            <a href="https://tusur.ru/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-older-news">
            <img src="/banner.png"></a>
            <a href="/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-fresh-news">Свежая&#160;новость</a>
            <a href="/ru/novosti-i-meropriyatiya/novosti/prosmotr/-/novost-older-news">Старая новость</a>
            </body></html>
            """;

    @Mock
    private TusurClient tusurClient;

    private TusurLinkSourceChecker checker;

    @BeforeEach
    void setUp() {
        TusurProperties properties = new TusurProperties();
        properties.setBaseUrl("https://tusur.ru");
        checker = new TusurLinkSourceChecker(tusurClient, properties);
    }

    @Test
    void shouldStoreBaselineSnapshotOnFirstNewsCheck() {
        mockPage(NEWS_PATH, PAGE_WITH_FRESH_NEWS);

        LinkCheckResult result = checker.check(null, new TusurParsedLink(NEWS_PATH));

        assertFalse(result.updated());
        assertEquals(FRESH_NEWS_PATH + "\n" + OLDER_NEWS_PATH, result.snapshot());
    }

    @Test
    void shouldDetectNewPublication() {
        mockPage(NEWS_PATH, PAGE_WITH_FRESH_NEWS);
        mockPage(
                FRESH_NEWS_PATH,
                "<div class=\"news-item\"><p>Подробное тело свежей новости для суммаризации.</p></div>");

        LinkCheckResult result = checker.check(OLDER_NEWS_PATH, new TusurParsedLink(NEWS_PATH));

        assertTrue(result.updated());
        assertTrue(result.description().contains("Свежая новость"));
        assertTrue(result.description().contains("https://tusur.ru" + FRESH_NEWS_PATH));
        assertTrue(result.description().contains("Превью: Подробное тело свежей новости для суммаризации."));
    }

    @Test
    void shouldNotReportUpdateWhenNewsSetIsSame() {
        mockPage(NEWS_PATH, PAGE_WITH_FRESH_NEWS);

        LinkCheckResult baseline = checker.check(null, new TusurParsedLink(NEWS_PATH));
        LinkCheckResult result = checker.check(baseline.snapshot(), new TusurParsedLink(NEWS_PATH));

        assertFalse(result.updated());
    }

    @Test
    void shouldNotReportUpdateWhenOldNewsDisappears() {
        mockPage(NEWS_PATH, PAGE_WITH_OLDER_NEWS);

        LinkCheckResult result =
                checker.check(FRESH_NEWS_PATH + "\n" + OLDER_NEWS_PATH, new TusurParsedLink(NEWS_PATH));

        assertFalse(result.updated());
        assertEquals(OLDER_NEWS_PATH, result.snapshot());
    }

    @Test
    void shouldFallBackToContentHashForPageWithoutNews() {
        mockPage("/ru/abiturientam", "<html><body><h1>Абитуриентам</h1></body></html>");

        LinkCheckResult baseline = checker.check(null, new TusurParsedLink("/ru/abiturientam"));

        assertFalse(baseline.updated());
        assertTrue(baseline.snapshot().startsWith("hash:"));

        mockPage("/ru/abiturientam", "<html><body><h1>Абитуриентам 2026</h1></body></html>");

        LinkCheckResult changed = checker.check(baseline.snapshot(), new TusurParsedLink("/ru/abiturientam"));

        assertTrue(changed.updated());
    }

    @Test
    void shouldIgnoreScriptChangesInContentHash() {
        mockPage(
                "/ru/abiturientam", "<html><script>var token='aaa';</script><body><h1>Абитуриентам</h1></body></html>");

        LinkCheckResult baseline = checker.check(null, new TusurParsedLink("/ru/abiturientam"));

        mockPage(
                "/ru/abiturientam", "<html><script>var token='bbb';</script><body><h1>Абитуриентам</h1></body></html>");

        LinkCheckResult result = checker.check(baseline.snapshot(), new TusurParsedLink("/ru/abiturientam"));

        assertFalse(result.updated());
    }

    @Test
    void shouldThrowWhenPageIsEmpty() {
        when(tusurClient.getPage(new TusurParsedLink(NEWS_PATH))).thenReturn(Optional.empty());
        TusurParsedLink parsedLink = new TusurParsedLink(NEWS_PATH);

        assertThrows(ExternalClientException.class, () -> checker.check(null, parsedLink));
    }

    private void mockPage(String path, String html) {
        when(tusurClient.getPage(new TusurParsedLink(path))).thenReturn(Optional.of(html));
    }
}
