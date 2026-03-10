package backend.academy.linktracker.scrapper.dto.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackoverflowQuestionItemResponse(
        @JsonProperty("question_id") long questionId,
        @JsonProperty("last_activity_date") long lastActivityDate,
        String title) {}
