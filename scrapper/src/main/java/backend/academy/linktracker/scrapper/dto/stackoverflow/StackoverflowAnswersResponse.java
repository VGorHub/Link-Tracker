package backend.academy.linktracker.scrapper.dto.stackoverflow;

import java.util.List;

public record StackoverflowAnswersResponse(List<StackoverflowAnswerItemResponse> items) {}
