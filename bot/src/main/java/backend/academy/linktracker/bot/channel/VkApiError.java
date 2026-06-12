package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VkApiError(
        @JsonProperty("error_code") Integer errorCode,
        @JsonProperty("error_msg") String errorMsg) {}
