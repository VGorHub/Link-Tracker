package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MaxUpdatesResponse(List<MaxUpdate> updates, Long marker) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MaxUpdate(@JsonProperty("update_type") String updateType, MaxMessage message) {

        public Long chatId() {
            return message != null && message.recipient() != null
                    ? message.recipient().chatId()
                    : null;
        }

        public String text() {
            return message != null && message.body() != null ? message.body().text() : null;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MaxMessage(MaxRecipient recipient, MaxBody body) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MaxRecipient(@JsonProperty("chat_id") Long chatId) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MaxBody(String text) {}
}
