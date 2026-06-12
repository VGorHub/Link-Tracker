package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.api.dto.Priority;
import backend.academy.linktracker.api.dto.UpdateRecipient;
import java.util.List;

public record ClassifiedUpdate(
        Long id, String url, String description, List<UpdateRecipient> recipients, Priority priority) {}
