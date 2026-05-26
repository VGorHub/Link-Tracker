package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.cache")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class CacheProperties {

    @NotNull
    @DurationUnit(ChronoUnit.MINUTES)
    private Duration defaultTtl = Duration.ofMinutes(10);

    private Map<String, @NotNull Duration> ttl = new LinkedHashMap<>();
}
