package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;
import backend.academy.linktracker.scrapper.service.link.StackoverflowParsedLink;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StackoverflowLinkSourceChecker implements LinkSourceChecker {

    private final StackoverflowClient stackoverflowClient;

    @Override
    public LinkSource source() {
        return LinkSource.STACKOVERFLOW;
    }

    @Override
    public LinkCheckResult check(String previousSnapshot, ParsedLink parsedLink) {
        StackoverflowParsedLink stackoverflowParsedLink = (StackoverflowParsedLink) parsedLink;
        StackoverflowQuestionItemResponse response =
                stackoverflowClient.getQuestion(stackoverflowParsedLink.questionId());

        String snapshot = String.valueOf(response.lastActivityDate());
        boolean updated = isUpdated(previousSnapshot, snapshot);

        String description = updated
                ? "StackOverflow question has new activity at " + Instant.ofEpochSecond(response.lastActivityDate())
                : "Изменений в StackOverflow question не найдено.";

        return new LinkCheckResult(snapshot, description, updated);
    }

    private boolean isUpdated(String previousSnapshot, String currentSnapshot) {
        if (currentSnapshot == null || currentSnapshot.isBlank()) {
            return false;
        }

        if (previousSnapshot == null || previousSnapshot.isBlank()) {
            return false;
        }

        return !previousSnapshot.equals(currentSnapshot);
    }
}
