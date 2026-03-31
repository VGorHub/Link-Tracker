package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkCheckerService;
import backend.academy.linktracker.scrapper.service.LinkUpdateNotificationService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LinkUpdateScheduler {

    private final LinkRepository linkRepository;
    private final LinkCheckerService linkCheckerService;
    private final LinkUpdateNotificationService linkUpdateNotificationService;

    @Scheduled(fixedDelayString = "${app.scheduler.interval:60000}")
    public void checkUpdates() {
        for (Link link : linkRepository.findAll()) {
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

        log.info("Link update scheduler iteration finished");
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
