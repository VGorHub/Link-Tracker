package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.notification")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class NotificationProperties {

    @NotEmpty
    private String transport = "kafka";

    @Valid
    @NotNull
    private Kafka kafka = new Kafka();

    @Getter
    @Setter
    @EqualsAndHashCode
    @NoArgsConstructor
    public static class Kafka {

        @NotEmpty
        private String topic = "link-updates";
    }
}
