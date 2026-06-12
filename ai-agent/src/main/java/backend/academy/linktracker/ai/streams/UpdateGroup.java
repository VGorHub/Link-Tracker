package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.Priority;
import java.util.ArrayList;
import java.util.List;

public record UpdateGroup(
        Long firstId, String firstUrl, List<String> descriptions, ChatChannel channel, Priority priority) {

    public static UpdateGroup empty() {
        return new UpdateGroup(null, null, List.of(), null, Priority.LOW);
    }

    public UpdateGroup add(ChatUpdate update) {
        List<String> merged = new ArrayList<>(descriptions);
        merged.add(update.description());

        Long resolvedId = firstId == null ? update.id() : firstId;
        String resolvedUrl = firstUrl == null ? update.url() : firstUrl;
        ChatChannel resolvedChannel = channel == null ? update.channel() : channel;
        Priority resolvedPriority =
                descriptions.isEmpty() ? update.priority() : maxPriority(priority, update.priority());

        return new UpdateGroup(resolvedId, resolvedUrl, merged, resolvedChannel, resolvedPriority);
    }

    public int size() {
        return descriptions.size();
    }

    private static Priority maxPriority(Priority first, Priority second) {
        return first.ordinal() >= second.ordinal() ? first : second;
    }
}
