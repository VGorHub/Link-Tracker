package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VkLongPollServerResponse(LongPollServer response, VkApiError error) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LongPollServer(String key, String server, String ts) {}
}
