package backend.academy.linktracker.scrapper.dto.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackoverflowCommentItemResponse(
        @JsonProperty("comment_id") long commentId,
        @JsonProperty("creation_date") long creationDate,
        String body,
        StackoverflowOwnerResponse owner) {}
