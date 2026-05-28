package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.http")
@Validated
@Getter
@Setter
public class HttpRetryProperties {

    @NotEmpty
    private Set<Integer> retryableStatuses;
}
