package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.ai.dto.Priority;
import java.util.List;

public record ClassifiedUpdate(Long id, String description, List<Long> tgChatIds, Priority priority) {}
