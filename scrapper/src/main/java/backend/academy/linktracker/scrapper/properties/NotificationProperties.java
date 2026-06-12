package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.notification")
@Validated
@Getter
@Setter
public class NotificationProperties {

    @NotEmpty
    private String transport = "kafka";

    @Valid
    private Kafka kafka = new Kafka();

    @Getter
    @Setter
    public static class Kafka {

        @NotEmpty
        private String topic = "link-updates";

        @NotEmpty
        private String rawUpdatesTopic = "link.raw-updates";

        private long heartbeatIntervalMs = 30_000;
    }
}
