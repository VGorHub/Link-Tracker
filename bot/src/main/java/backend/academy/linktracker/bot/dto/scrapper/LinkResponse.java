package backend.academy.linktracker.bot.dto.scrapper;

import java.util.List;

public record LinkResponse(long id, String url, List<String> tags) {}
