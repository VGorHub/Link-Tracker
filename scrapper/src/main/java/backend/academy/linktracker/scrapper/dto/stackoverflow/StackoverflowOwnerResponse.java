package backend.academy.linktracker.scrapper.dto.stackoverflow;

import com.fasterxml.jackson.annotation.JsonProperty;

public record StackoverflowOwnerResponse(
        @JsonProperty("display_name") String displayName) {}
