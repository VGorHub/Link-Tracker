package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.ai.dto.Priority;
import java.util.ArrayList;
import java.util.List;

public record UpdateGroup(Long firstId, List<String> descriptions, Priority priority) {

    public static UpdateGroup empty() {
        return new UpdateGroup(null, List.of(), Priority.LOW);
    }

    public UpdateGroup add(ChatUpdate update) {
        List<String> merged = new ArrayList<>(descriptions);
        merged.add(update.description());

        Long resolvedId = firstId == null ? update.id() : firstId;
        Priority resolvedPriority =
                descriptions.isEmpty() ? update.priority() : Priority.max(priority, update.priority());

        return new UpdateGroup(resolvedId, merged, resolvedPriority);
    }

    public int size() {
        return descriptions.size();
    }
}
