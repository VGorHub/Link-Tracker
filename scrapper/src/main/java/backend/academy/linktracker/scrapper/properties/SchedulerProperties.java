package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.scheduler")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class SchedulerProperties {

    private static final Duration DEFAULT_INTERVAL = Duration.ofMinutes(1);
    private static final int MIN_BATCH_SIZE = 50;
    private static final int MAX_BATCH_SIZE = 500;
    private static final int DEFAULT_BATCH_SIZE = 100;
    private static final int MIN_PARALLELISM = 1;
    private static final int DEFAULT_PARALLELISM = 1;

    @DurationUnit(ChronoUnit.MILLIS)
    private Duration interval = DEFAULT_INTERVAL;

    @Min(MIN_BATCH_SIZE)
    @Max(MAX_BATCH_SIZE)
    private int batchSize = DEFAULT_BATCH_SIZE;

    @Min(MIN_PARALLELISM)
    private int parallelism = DEFAULT_PARALLELISM;
}
