package backend.academy.linktracker.scrapper.scheduler;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.service.LinkUpdateBatchProcessor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateSchedulerTest {

    @Mock
    private LinkUpdateBatchProcessor linkUpdateBatchProcessor;

    private LinkUpdateScheduler scheduler;

    @Test
    void shouldProcessAllAvailableBatches() {
        scheduler = new LinkUpdateScheduler(linkUpdateBatchProcessor);
        when(linkUpdateBatchProcessor.processNextBatch()).thenReturn(2, 1, 0);

        scheduler.checkUpdates();

        verify(linkUpdateBatchProcessor, times(3)).processNextBatch();
    }

    @Test
    void shouldFinishWhenNoLinksClaimed() {
        scheduler = new LinkUpdateScheduler(linkUpdateBatchProcessor);
        when(linkUpdateBatchProcessor.processNextBatch()).thenReturn(0);

        scheduler.checkUpdates();

        verify(linkUpdateBatchProcessor).processNextBatch();
    }
}
