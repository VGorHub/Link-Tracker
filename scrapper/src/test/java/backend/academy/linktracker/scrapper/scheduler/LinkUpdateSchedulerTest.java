package backend.academy.linktracker.scrapper.scheduler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkCheckerService;
import backend.academy.linktracker.scrapper.service.LinkUpdateNotificationService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateSchedulerTest {

    @Mock
    private LinkRepository linkRepository;

    @Mock
    private LinkCheckerService linkCheckerService;

    @Mock
    private LinkUpdateNotificationService linkUpdateNotificationService;

    @InjectMocks
    private LinkUpdateScheduler scheduler;

    @Test
    void shouldSaveUpdatedSnapshotAndNotify() {
        Link link = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, "old", null);
        when(linkRepository.findAll()).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenReturn(new LinkCheckResult("new", "updated", true));

        scheduler.checkUpdates();

        ArgumentCaptor<Link> linkCaptor = ArgumentCaptor.forClass(Link.class);
        verify(linkRepository).save(linkCaptor.capture());
        assertEquals("new", linkCaptor.getValue().getLastSnapshot());
        assertNotNull(linkCaptor.getValue().getLastCheckedAt());
        verify(linkUpdateNotificationService).notifyAboutUpdate(link, "updated");
    }

    @Test
    void shouldSkipNotificationOnExternalClientException() {
        Link link = new Link(1L, "https://github.com/test-owner/test-repo", LinkSource.GITHUB, "old", null);
        when(linkRepository.findAll()).thenReturn(List.of(link));
        when(linkCheckerService.check(link)).thenThrow(new ExternalClientException("boom"));

        scheduler.checkUpdates();

        verify(linkRepository, never()).save(link);
        verify(linkUpdateNotificationService, never()).notifyAboutUpdate(link, "updated");
    }
}
