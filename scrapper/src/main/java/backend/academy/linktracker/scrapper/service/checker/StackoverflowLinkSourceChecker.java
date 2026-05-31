package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.model.StackoverflowActivity;
import backend.academy.linktracker.scrapper.service.UpdateDescriptionFormatter;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;
import backend.academy.linktracker.scrapper.service.link.StackoverflowParsedLink;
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
        long questionId = stackoverflowParsedLink.questionId();
        StackoverflowQuestionItemResponse question = stackoverflowClient
                .getQuestion(questionId)
                .orElseThrow(
                        () -> new ExternalClientException("StackOverflow не вернул данные по вопросу " + questionId));
        StackoverflowAnswerItemResponse answer =
                stackoverflowClient.getLatestAnswer(questionId).orElse(null);
        StackoverflowCommentItemResponse comment =
                stackoverflowClient.getLatestComment(questionId).orElse(null);

        StackoverflowActivity activity = selectLatestActivity(question, answer, comment);
        String snapshot = resolveSnapshot(question, activity);
        boolean updated = isUpdated(previousSnapshot, snapshot);
        String description = resolveDescription(activity, updated);
        String author = activity == null ? null : activity.author();

        return new LinkCheckResult(snapshot, description, updated, author);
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

    private StackoverflowActivity selectLatestActivity(
            StackoverflowQuestionItemResponse question,
            StackoverflowAnswerItemResponse answer,
            StackoverflowCommentItemResponse comment) {
        if (answer == null && comment == null) {
            return null;
        }

        if (comment == null || (answer != null && answer.creationDate() >= comment.creationDate())) {
            return new StackoverflowActivity(
                    "answer:" + answer.answerId(),
                    UpdateDescriptionFormatter.formatStackoverflowAnswer(question, answer),
                    answer.owner() == null ? null : answer.owner().displayName());
        }

        return new StackoverflowActivity(
                "comment:" + comment.commentId(),
                UpdateDescriptionFormatter.formatStackoverflowComment(question, comment),
                comment.owner() == null ? null : comment.owner().displayName());
    }

    private String resolveSnapshot(StackoverflowQuestionItemResponse question, StackoverflowActivity activity) {
        return activity == null ? String.valueOf(question.lastActivityDate()) : activity.snapshot();
    }

    private String resolveDescription(StackoverflowActivity activity, boolean updated) {
        if (!updated || activity == null) {
            return "Изменений в StackOverflow question не найдено.";
        }

        return activity.description();
    }
}
