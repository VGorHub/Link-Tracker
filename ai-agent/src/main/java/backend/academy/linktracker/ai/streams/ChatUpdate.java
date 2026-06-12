package backend.academy.linktracker.ai.streams;

import backend.academy.linktracker.api.dto.ChatChannel;
import backend.academy.linktracker.api.dto.Priority;

public record ChatUpdate(Long id, String url, String description, ChatChannel channel, Priority priority) {}
