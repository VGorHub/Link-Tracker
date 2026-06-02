package backend.academy.linktracker.scrapper.metrics;

import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class LinkMetrics {

    private static final String METRIC_NAME = "links_on_track_total";
    private static final String SOURCE_TAG = "tracked_source";

    private final LinkRepository linkRepository;

    public LinkMetrics(MeterRegistry meterRegistry, LinkRepository linkRepository) {
        this.linkRepository = linkRepository;
        for (LinkSource source : LinkSource.values()) {
            Gauge.builder(METRIC_NAME, this, metrics -> metrics.countBySource(source))
                    .tag(SOURCE_TAG, source.name().toLowerCase(Locale.ROOT))
                    .description("Количество ссылок в БД, поставленных на мониторинг")
                    .register(meterRegistry);
        }
    }

    private double countBySource(LinkSource source) {
        return linkRepository.findAll().stream()
                .filter(link -> link.getSource() == source)
                .count();
    }
}
