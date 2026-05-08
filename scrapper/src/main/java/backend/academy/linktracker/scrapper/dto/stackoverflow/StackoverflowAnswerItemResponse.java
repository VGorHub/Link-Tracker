package backend.academy.linktracker.scrapper.dto.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackoverflowAnswerItemResponse(
        @JsonProperty("answer_id") long answerId,
        @JsonProperty("creation_date") long creationDate,
        String body,
        StackoverflowOwnerResponse owner) {}
