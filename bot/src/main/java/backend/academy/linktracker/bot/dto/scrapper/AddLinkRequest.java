package backend.academy.linktracker.bot.dto.scrapper;

import java.util.List;

public record AddLinkRequest(String link, List<String> tags) {}
