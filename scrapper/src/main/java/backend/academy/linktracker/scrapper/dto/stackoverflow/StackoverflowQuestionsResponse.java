package backend.academy.linktracker.scrapper.dto.stackoverflow;

import java.util.List;

public record StackoverflowQuestionsResponse(List<StackoverflowQuestionItemResponse> items) {}
