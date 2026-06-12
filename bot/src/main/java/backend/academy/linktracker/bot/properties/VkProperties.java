package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.vk")
@Validated
@Getter
@Setter
public class VkProperties {

    private boolean enabled;

    private String url;

    private String token;

    private String groupId;

    private String apiVersion = "5.199";

    private int longPollWait = 25;

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration connectTimeout = Duration.ofSeconds(3);

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration readTimeout = Duration.ofSeconds(35);

    @NotNull
    @DurationUnit(ChronoUnit.MILLIS)
    private Duration pollInterval = Duration.ofSeconds(1);

    public boolean hasToken() {
        return token != null && !token.isBlank();
    }

    public String getGroupId() {
        if (groupId != null && groupId.startsWith("club")) {
            return groupId.substring("club".length());
        }
        return groupId;
    }
}
