package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.notification.kafka.consumer")
@Validated
@Getter
@Setter
public class NotificationKafkaConsumerProperties {

    @DurationUnit(ChronoUnit.MILLIS)
    private Duration retryInterval = Duration.ofSeconds(1);

    @Min(0)
    private long maxRetryAttempts = 3;

    @NotEmpty
    private String dltSuffix = ".DLT";
}
