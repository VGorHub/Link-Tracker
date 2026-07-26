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

    private static final int PREVIEW_LIMIT = 1200;
    private static final String EMPTY_PREVIEW = "Нет описания";

    public static String formatGithub(GithubIssueResponse issue) {
        String type = issue.isPullRequest() ? "PR" : "Issue";
        return String.format(
                "GitHub: новый %s%nНазвание: %s%nПользователь: %s%nСоздано: %s%nПревью: %s%n",
                type,
                fallback(issue.title(), "Без названия"),
                fallback(issue.user() == null ? null : issue.user().login(), "unknown"),
                fallback(issue.createdAt(), "unknown"),
                preview(issue.body()));
    }

    public static String formatStackoverflowAnswer(
            StackoverflowQuestionItemResponse question, StackoverflowAnswerItemResponse answer) {
        return String.format(
                "StackOverflow: новый ответ%nВопрос: %s%nПользователь: %s%nСоздано: %s%nПревью: %s%n",
                fallback(question.title(), "Без названия"),
                fallback(answer.owner() == null ? null : answer.owner().displayName(), "unknown"),
                Instant.ofEpochSecond(answer.creationDate()),
                preview(answer.body()));
    }

    public static String formatStackoverflowComment(
            StackoverflowQuestionItemResponse question, StackoverflowCommentItemResponse comment) {
        return String.format(
                "StackOverflow: новый комментарий%nВопрос: %s%nПользователь: %s%nСоздано: %s%nПревью: %s%n",
                fallback(question.title(), "Без названия"),
                fallback(comment.owner() == null ? null : comment.owner().displayName(), "unknown"),
                Instant.ofEpochSecond(comment.creationDate()),
                preview(comment.body()));
    }

    public static String formatTusurNews(String title, String url, String body) {
        String bodyPreview = preview(body);
        if (body == null || body.isBlank() || EMPTY_PREVIEW.equals(bodyPreview)) {
            // тело статьи недоступно — старый формат (только заголовок + ссылка)
            return String.format(
                    "ТУСУР: новая публикация%nЗаголовок: %s%nСсылка: %s%n",
                    preview(fallback(title, "Без названия")), fallback(url, "unknown"));
        }
        // тело есть — кладём его в "Превью: ", чтобы ai-agent смог суммаризировать
        return String.format(
                "ТУСУР: новая публикация%nЗаголовок: %s%nСсылка: %s%nПревью: %s%n",
                preview(fallback(title, "Без названия")), fallback(url, "unknown"), bodyPreview);
    }

    static String preview(String rawText) {
        String normalized = normalizeText(rawText);
        if (normalized.isEmpty()) {
            return EMPTY_PREVIEW;
        }

        if (normalized.length() <= PREVIEW_LIMIT) {
            return normalized;
        }

        return normalized.substring(0, PREVIEW_LIMIT).trim();
    }

    private static String normalizeText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        String withoutTags = rawText.replaceAll("<[^>]*>", " ");
        String decoded = StringEscapeUtils.unescapeHtml4(withoutTags);
        return decoded.replace((char) 0x00A0, ' ').replaceAll("\\s+", " ").trim();
    }

    private static String fallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
