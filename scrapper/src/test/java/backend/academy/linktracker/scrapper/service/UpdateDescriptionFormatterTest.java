package backend.academy.linktracker.scrapper.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.dto.github.GithubIssueResponse;
import backend.academy.linktracker.scrapper.dto.github.GithubUserResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowOwnerResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import org.junit.jupiter.api.Test;

class UpdateDescriptionFormatterTest {

    @Test
    void shouldTrimPreviewToSummarizationFriendlyLength() {
        String preview = UpdateDescriptionFormatter.preview("a".repeat(1_250));

        assertEquals(1_200, preview.length());
    }

    @Test
    void shouldStripHtmlFromPreview() {
        String preview = UpdateDescriptionFormatter.preview("<p>Hello&nbsp;<b>world</b></p>");

        assertEquals("Hello world", preview);
    }

    @Test
    void shouldFormatGithubUpdate() {
        GithubIssueResponse issue = new GithubIssueResponse(
                1L, "Fix bug", "Body", "2025-01-02T00:00:00Z", new GithubUserResponse("octocat"), null);

        String description = UpdateDescriptionFormatter.formatGithub(issue);

        assertTrue(description.contains("GitHub: новый Issue"));
        assertTrue(description.contains("Название: Fix bug"));
        assertTrue(description.contains("Пользователь: octocat"));
    }

    @Test
    void shouldFormatStackoverflowAnswerUpdate() {
        StackoverflowQuestionItemResponse question = new StackoverflowQuestionItemResponse(42L, 100L, "Question");
        StackoverflowAnswerItemResponse answer =
                new StackoverflowAnswerItemResponse(7L, 200L, "Answer", new StackoverflowOwnerResponse("Jon"));

        String description = UpdateDescriptionFormatter.formatStackoverflowAnswer(question, answer);

        assertTrue(description.contains("StackOverflow: новый ответ"));
        assertTrue(description.contains("Вопрос: Question"));
        assertTrue(description.contains("Пользователь: Jon"));
    }

    @Test
    void shouldFormatStackoverflowCommentUpdate() {
        StackoverflowQuestionItemResponse question = new StackoverflowQuestionItemResponse(42L, 100L, "Question");
        StackoverflowCommentItemResponse comment =
                new StackoverflowCommentItemResponse(9L, 300L, "Comment", new StackoverflowOwnerResponse("Kate"));

        String description = UpdateDescriptionFormatter.formatStackoverflowComment(question, comment);

        assertTrue(description.contains("StackOverflow: новый комментарий"));
        assertTrue(description.contains("Вопрос: Question"));
        assertTrue(description.contains("Пользователь: Kate"));
    }
}
