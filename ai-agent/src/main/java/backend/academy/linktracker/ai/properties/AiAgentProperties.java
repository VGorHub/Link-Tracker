package backend.academy.linktracker.ai.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "ai-agent")
@Validated
@Getter
@Setter
public class AiAgentProperties {

    @Valid
    private Kafka kafka = new Kafka();

    @Valid
    private Filtering filtering = new Filtering();

    @Valid
    private Summarization summarization = new Summarization();

    @Valid
    private Prioritization prioritization = new Prioritization();

    @Valid
    private Grouping grouping = new Grouping();

    @Getter
    @Setter
    public static class Kafka {

        @NotEmpty
        private String inputTopic;

        @NotEmpty
        private String outputTopic;
    }

    @Getter
    @Setter
    public static class Filtering {

        private List<String> stopWords = new ArrayList<>();

        private List<String> excludedAuthors = new ArrayList<>();

        @PositiveOrZero
        private int minLength;
    }

    @Getter
    @Setter
    public static class Prioritization {

        private List<String> highKeywords = new ArrayList<>();

        private List<String> lowKeywords = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class Grouping {

        @NotNull
        @DurationUnit(ChronoUnit.MILLIS)
        private Duration window;
    }

    @Getter
    @Setter
    public static class Summarization {

        @Positive
        private int threshold;

        @Valid
        private Api api = new Api();

        @Getter
        @Setter
        public static class Api {

            @NotEmpty
            private String url;

            @NotEmpty
            private String model;

            @NotEmpty
            private String token;

            @NotNull
            @DurationUnit(ChronoUnit.MILLIS)
            private Duration connectTimeout;

            @NotNull
            @DurationUnit(ChronoUnit.MILLIS)
            private Duration readTimeout;

            @Positive
            private int maxLength;

            @PositiveOrZero
            private int minLength;
        }
    }
}
