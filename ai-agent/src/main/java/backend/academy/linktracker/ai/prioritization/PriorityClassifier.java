package backend.academy.linktracker.ai.prioritization;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.api.dto.Priority;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PriorityClassifier {

    private final AiAgentProperties properties;

    public Priority classify(String text) {
        String lowerText = text.toLowerCase(Locale.ROOT);

        if (containsAny(lowerText, properties.getPrioritization().getHighKeywords())) {
            return Priority.HIGH;
        }

        if (containsAny(lowerText, properties.getPrioritization().getLowKeywords())) {
            return Priority.LOW;
        }

        return Priority.MEDIUM;
    }

    private boolean containsAny(String lowerText, List<String> keywords) {
        return keywords.stream()
                .map(keyword -> keyword.toLowerCase(Locale.ROOT))
                .anyMatch(lowerText::contains);
    }
}
