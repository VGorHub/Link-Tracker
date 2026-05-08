package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.properties.SchedulerProperties;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkUpdateBatchProcessor {

    private final LinkRepository linkRepository;
    private final LinkCheckerService linkCheckerService;
    private final LinkUpdateNotificationService linkUpdateNotificationService;
    private final SchedulerProperties schedulerProperties;

    @Transactional
    public int processNextBatch() {
        List<Link> batch = linkRepository.claimNextBatch(schedulerProperties.getBatchSize());
        for (Link link : batch) {
            processLinkSafely(link);
        }
        return batch.size();
    }

    private void processLinkSafely(Link link) {
        try {
            processLink(link);
        } catch (ExternalClientException exception) {
            log.atWarn()
                    .addKeyValue("linkId", link.getId())
                    .addKeyValue("url", link.getUrl())
                    .log("Failed to check external link: {}", exception.getMessage());
        } catch (Exception exception) {
            log.atError()
                    .addKeyValue("linkId", link.getId())
                    .addKeyValue("url", link.getUrl())
                    .setCause(exception)
                    .log("Unexpected error during link checking");
        }
    }

    private void processLink(Link link) {
        LinkCheckResult result = linkCheckerService.check(link);

        link.setLastCheckedAt(Instant.now());

        if (result.snapshot() != null && !result.snapshot().isBlank()) {
            link.setLastSnapshot(result.snapshot());
        }

        linkRepository.save(link);

        if (result.updated()) {
            linkUpdateNotificationService.notifyAboutUpdate(link, result.description());
        }
    }
}
