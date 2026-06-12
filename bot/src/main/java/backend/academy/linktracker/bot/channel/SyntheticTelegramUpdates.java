package backend.academy.linktracker.bot.channel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.utility.BotUtils;
import java.util.Map;
import lombok.experimental.UtilityClass;

@UtilityClass
class SyntheticTelegramUpdates {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static Update fromText(long chatId, String text) throws JsonProcessingException {
        Map<String, Object> chat = Map.of("id", chatId, "type", "private");
        Map<String, Object> message = Map.of("message_id", 0, "date", 0, "chat", chat, "text", text);
        Map<String, Object> update = Map.of("update_id", 0, "message", message);
        return BotUtils.parseUpdate(OBJECT_MAPPER.writeValueAsString(update));
    }
}
