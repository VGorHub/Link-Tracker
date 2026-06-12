package backend.academy.linktracker.scrapper.service.checker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.scrapper.client.StackoverflowClient;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowAnswerItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowCommentItemResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowOwnerResponse;
import backend.academy.linktracker.scrapper.dto.stackoverflow.StackoverflowQuestionItemResponse;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.link.StackoverflowParsedLink;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StackoverflowLinkSourceCheckerTest {

    private static final long QUESTION_ID = 123L;
    private static final StackoverflowQuestionItemResponse QUESTION =
            new StackoverflowQuestionItemResponse(QUESTION_ID, 1000L, "Test question");

    @Mock
    private StackoverflowClient stackoverflowClient;

    @InjectMocks
    private StackoverflowLinkSourceChecker checker;

    @Test
    void shouldReturnSource() {
        assertEquals(LinkSource.STACKOVERFLOW, checker.source());
    }

    @Test
    void shouldThrowWhenQuestionMissing() {
        when(stackoverflowClient.getQuestion(QUESTION_ID)).thenReturn(Optional.empty());
        StackoverflowParsedLink parsedLink = new StackoverflowParsedLink(QUESTION_ID);

        assertThrows(ExternalClientException.class, () -> checker.check(null, parsedLink));
    }

    @Test
    void shouldUseQuestionActivityWhenNoAnswersAndComments() {
        when(stackoverflowClient.getQuestion(QUESTION_ID)).thenReturn(Optional.of(QUESTION));
        when(stackoverflowClient.getLatestAnswer(QUESTION_ID)).thenReturn(Optional.empty());
        when(stackoverflowClient.getLatestComment(QUESTION_ID)).thenReturn(Optional.empty());

        LinkCheckResult result = checker.check(null, new StackoverflowParsedLink(QUESTION_ID));

        assertFalse(result.updated());
        assertEquals("1000", result.snapshot());
    }

    @Test
    void shouldDetectNewAnswerAsLatestActivity() {
        StackoverflowAnswerItemResponse answer =
                new StackoverflowAnswerItemResponse(7L, 2000L, "Answer body", new StackoverflowOwnerResponse("Alice"));
        StackoverflowCommentItemResponse comment =
                new StackoverflowCommentItemResponse(8L, 1500L, "Comment body", new StackoverflowOwnerResponse("Bob"));
        when(stackoverflowClient.getQuestion(QUESTION_ID)).thenReturn(Optional.of(QUESTION));
        when(stackoverflowClient.getLatestAnswer(QUESTION_ID)).thenReturn(Optional.of(answer));
        when(stackoverflowClient.getLatestComment(QUESTION_ID)).thenReturn(Optional.of(comment));

        LinkCheckResult result = checker.check("answer:1", new StackoverflowParsedLink(QUESTION_ID));

        assertTrue(result.updated());
        assertEquals("answer:7", result.snapshot());
        assertEquals("Alice", result.author());
        assertTrue(result.description().contains("новый ответ"));
    }

    @Test
    void shouldDetectNewCommentAsLatestActivity() {
        StackoverflowAnswerItemResponse answer =
                new StackoverflowAnswerItemResponse(7L, 1000L, "Answer body", new StackoverflowOwnerResponse("Alice"));
        StackoverflowCommentItemResponse comment =
                new StackoverflowCommentItemResponse(8L, 2000L, "Comment body", new StackoverflowOwnerResponse("Bob"));
        when(stackoverflowClient.getQuestion(QUESTION_ID)).thenReturn(Optional.of(QUESTION));
        when(stackoverflowClient.getLatestAnswer(QUESTION_ID)).thenReturn(Optional.of(answer));
        when(stackoverflowClient.getLatestComment(QUESTION_ID)).thenReturn(Optional.of(comment));

        LinkCheckResult result = checker.check("answer:7", new StackoverflowParsedLink(QUESTION_ID));

        assertTrue(result.updated());
        assertEquals("comment:8", result.snapshot());
        assertEquals("Bob", result.author());
        assertTrue(result.description().contains("новый комментарий"));
    }

    @Test
    void shouldNotReportUpdateWhenSnapshotUnchanged() {
        StackoverflowAnswerItemResponse answer =
                new StackoverflowAnswerItemResponse(7L, 2000L, "Answer body", new StackoverflowOwnerResponse("Alice"));
        when(stackoverflowClient.getQuestion(QUESTION_ID)).thenReturn(Optional.of(QUESTION));
        when(stackoverflowClient.getLatestAnswer(QUESTION_ID)).thenReturn(Optional.of(answer));
        when(stackoverflowClient.getLatestComment(QUESTION_ID)).thenReturn(Optional.empty());

        LinkCheckResult result = checker.check("answer:7", new StackoverflowParsedLink(QUESTION_ID));

        assertFalse(result.updated());
        assertEquals("Изменений в StackOverflow question не найдено.", result.description());
    }
}
