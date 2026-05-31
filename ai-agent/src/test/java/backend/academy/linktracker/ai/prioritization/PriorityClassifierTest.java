package backend.academy.linktracker.ai.prioritization;

import static org.junit.jupiter.api.Assertions.assertEquals;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.api.dto.Priority;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PriorityClassifierTest {

    private PriorityClassifier classifier;

    @BeforeEach
    void setUp() {
        AiAgentProperties properties = new AiAgentProperties();
        properties.getPrioritization().setHighKeywords(List.of("critical", "urgent", "breaking", "security"));
        properties.getPrioritization().setLowKeywords(List.of("minor", "typo", "chore", "docs"));
        classifier = new PriorityClassifier(properties);
    }

    @Test
    void shouldReturnHighWhenHighKeywordPresent() {
        assertEquals(Priority.HIGH, classifier.classify("Найден critical баг в авторизации"));
    }

    @Test
    void shouldReturnMediumWhenNoKeywords() {
        assertEquals(Priority.MEDIUM, classifier.classify("Обновлена страница профиля пользователя"));
    }

    @Test
    void shouldReturnLowWhenLowKeywordPresent() {
        assertEquals(Priority.LOW, classifier.classify("Исправлена typo в readme"));
    }

    @Test
    void shouldPreferHighOverLowWhenBothPresent() {
        assertEquals(Priority.HIGH, classifier.classify("critical fix и заодно typo"));
    }
}
