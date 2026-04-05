package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.service.LinkUpdateBatchProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {

    private final LinkUpdateBatchProcessor linkUpdateBatchProcessor;

    @Scheduled(fixedDelayString = "${app.scheduler.interval:60000}")
    public void checkUpdates() {
        int processedLinks;
        do {
            processedLinks = linkUpdateBatchProcessor.processNextBatch();
        } while (processedLinks > 0);

        log.info("Link update scheduler iteration finished");
    }
}
