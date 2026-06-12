package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VkUpdatesResponse(String ts, Integer failed, List<VkUpdate> updates) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VkUpdate(String type, VkUpdateObject object) {

        public Long peerId() {
            return object != null && object.message() != null ? object.message().peerId() : null;
        }

        public String text() {
            return object != null && object.message() != null ? object.message().text() : null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VkUpdateObject(VkMessage message) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record VkMessage(@JsonProperty("peer_id") Long peerId, String text) {}
}
