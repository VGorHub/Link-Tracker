package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import java.time.Instant;
import lombok.experimental.UtilityClass;
import org.apache.commons.text.StringEscapeUtils;

@UtilityClass
public class UpdateDescriptionFormatter {

    private static final int PREVIEW_LIMIT = 200;

    public static String formatGithub(GithubIssueResponse issue) {
        String type = issue.isPullRequest() ? "PR" : "Issue";
        return """
                GitHub: новый %s
                Название: %s
                Пользователь: %s
                Создано: %s
                Превью: %s
                """.formatted(
                        type,
                        fallback(issue.title(), "Без названия"),
                        fallback(issue.user() == null ? null : issue.user().login(), "unknown"),
                        fallback(issue.createdAt(), "unknown"),
                        preview(issue.body()));
    }

    public static String formatStackoverflowAnswer(
            StackoverflowQuestionItemResponse question, StackoverflowAnswerItemResponse answer) {
        return """
                StackOverflow: новый ответ
                Вопрос: %s
                Пользователь: %s
                Создано: %s
                Превью: %s
                """.formatted(
                        fallback(question.title(), "Без названия"),
                        fallback(answer.owner() == null ? null : answer.owner().displayName(), "unknown"),
                        Instant.ofEpochSecond(answer.creationDate()),
                        preview(answer.body()));
    }

    public static String formatStackoverflowComment(
            StackoverflowQuestionItemResponse question, StackoverflowCommentItemResponse comment) {
        return """
                StackOverflow: новый комментарий
                Вопрос: %s
                Пользователь: %s
                Создано: %s
                Превью: %s
                """.formatted(
                fallback(question.title(), "Без названия"),
                fallback(comment.owner() == null ? null : comment.owner().displayName(), "unknown"),
                Instant.ofEpochSecond(comment.creationDate()),
                preview(comment.body()));
    }

    static String preview(String rawText) {
        String normalized = normalizeText(rawText);
        if (normalized.isEmpty()) {
            return "Нет описания";
        }

        if (normalized.length() <= PREVIEW_LIMIT) {
            return normalized;
        }

        return normalized.substring(0, PREVIEW_LIMIT);
    }

    private static String normalizeText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        String withoutTags = rawText.replaceAll("<[^>]*>", " ");
        String decoded = StringEscapeUtils.unescapeHtml4(withoutTags);
        return decoded.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
    }

    private static String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
