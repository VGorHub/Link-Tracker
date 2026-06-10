package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.telegram")
@Validated
@Getter
@Setter
public class TelegramProperties {

    @NotEmpty
    @URL
    private String url;

    @NotEmpty
    private String token;

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration connectTimeout;

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration readTimeout;

    @DurationUnit(ChronoUnit.MILLIS)
    private Duration updateListenerSleep = Duration.ofSeconds(1);

    private boolean debug;

    private boolean enabled = true;
}
