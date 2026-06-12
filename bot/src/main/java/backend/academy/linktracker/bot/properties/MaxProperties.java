package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.max")
@Validated
@Getter
@Setter
public class MaxProperties {

    private boolean enabled;

    private String url;

    private String token;

    private int longPollTimeout = 25;

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration connectTimeout = Duration.ofSeconds(3);

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration readTimeout = Duration.ofSeconds(35);

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration pollInterval = Duration.ofSeconds(2);
}
