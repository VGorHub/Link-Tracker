package backend.academy.linktracker.scrapper.dto.stackoverflow;

import java.util.List;

public record StackoverflowCommentsResponse(List<StackoverflowCommentItemResponse> items) {}
