package backend.academy.linktracker.ai.filter;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.api.dto.RawLinkUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UpdateFilter {

    private final AiAgentProperties properties;

    public boolean accept(RawLinkUpdate update) {
        String description = update.getDescription();

        if (description.length() < properties.getFiltering().getMinLength()) {
            return false;
        }

        if (containsStopWord(description)) {
            return false;
        }

        return !isExcludedAuthor(update.getAuthor());
    }

    private boolean containsStopWord(String description) {
        String lowerDescription = description.toLowerCase();
        return properties.getFiltering().getStopWords().stream()
                .map(String::toLowerCase)
                .anyMatch(lowerDescription::contains);
    }

    private boolean isExcludedAuthor(String author) {
        if (author == null) {
            return false;
        }
        return properties.getFiltering().getExcludedAuthors().stream().anyMatch(author::equalsIgnoreCase);
    }
}
