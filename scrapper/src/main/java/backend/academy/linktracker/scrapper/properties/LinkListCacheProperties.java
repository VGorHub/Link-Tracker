package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.cache.links")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class LinkListCacheProperties {

    private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);

    private boolean enabled = true;

    @NotBlank
    private String keyPrefix = "links";

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration ttl = DEFAULT_TTL;
}
