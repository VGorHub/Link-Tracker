package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MaxUpdatesResponse(List<MaxUpdate> updates, Long marker) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MaxUpdate(
            @JsonProperty("update_type") String updateType,
            @JsonProperty("chat_id") Long directChatId,
            MaxMessage message) {

        public Long chatId() {
            if (message != null && message.recipient() != null) {
                return message.recipient().chatId();
            }
            return directChatId;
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
