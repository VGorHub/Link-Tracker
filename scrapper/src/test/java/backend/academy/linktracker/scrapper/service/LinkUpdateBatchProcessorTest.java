package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.exception.BotClientException;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.properties.SchedulerProperties;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateBatchProcessorTest {

    private static final String URL = "https://github.com/owner/repo";

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private LinkCheckerService linkCheckerService;

    @Mock
    private LinkUpdateNotificationService linkUpdateNotificationService;

    private LinkUpdateBatchProcessor processor;

    @BeforeEach
    void setUp() {
        SchedulerProperties properties = new SchedulerProperties();
        properties.setBatchSize(10);
        processor = new LinkUpdateBatchProcessor(
                linkRepository, linkCheckerService, linkUpdateNotificationService, properties);
    }

    @Test
    void shouldNotifyAndStoreSnapshotForUpdatedLink() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, "old", null);
        when(linkRepository.claimNextBatch(eq(10), any(Instant.class))).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenReturn(new LinkCheckResult("new", "Новый PR", true, "alice"));

        int processed = processor.processNextBatch();

        assertEquals(1, processed);
        assertEquals("new", link.getLastSnapshot());
        verify(linkRepository).save(link);
        verify(linkUpdateNotificationService).notifyAboutUpdate(link, "Новый PR", "alice");
    }

    @Test
    void shouldKeepPreviousSnapshotWhenCheckerReturnsBlank() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, "old", null);
        when(linkRepository.claimNextBatch(eq(10), any(Instant.class))).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenReturn(new LinkCheckResult(" ", "nothing", false, null));

        processor.processNextBatch();

        assertEquals("old", link.getLastSnapshot());
        verify(linkUpdateNotificationService, never()).notifyAboutUpdate(any(Link.class), anyString(), any());
    }

    @Test
    void shouldContinueBatchAfterExternalClientFailure() {
        Link failing = new Link(1L, URL, LinkSource.GITHUB, null, null);
        Link healthy = new Link(2L, "https://github.com/owner/other", LinkSource.GITHUB, null, null);
        when(linkRepository.claimNextBatch(eq(10), any(Instant.class))).thenReturn(List.of(failing, healthy));
        when(linkCheckerService.check(failing)).thenThrow(new ExternalClientException("GitHub недоступен"));
        when(linkCheckerService.check(healthy)).thenReturn(new LinkCheckResult("snap", "ok", false, null));

        int processed = processor.processNextBatch();

        assertEquals(2, processed);
        verify(linkRepository).save(healthy);
    }

    @Test
    void shouldContinueBatchAfterNotificationFailure() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, null, null);
        when(linkRepository.claimNextBatch(eq(10), any(Instant.class))).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenThrow(new BotClientException("bot недоступен"));

        assertEquals(1, processor.processNextBatch());
    }

    @Test
    void shouldContinueBatchAfterUnexpectedFailure() {
        Link link = new Link(1L, URL, LinkSource.GITHUB, null, null);
        when(linkRepository.claimNextBatch(eq(10), any(Instant.class))).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenThrow(new IllegalStateException("boom"));

        assertEquals(1, processor.processNextBatch());
    }
}
