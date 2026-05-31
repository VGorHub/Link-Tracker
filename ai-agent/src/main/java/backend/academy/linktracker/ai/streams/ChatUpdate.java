package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.ai.dto.Priority;

public record ChatUpdate(Long id, String description, Priority priority) {}
