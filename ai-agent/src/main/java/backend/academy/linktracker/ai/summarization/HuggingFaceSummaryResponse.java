package backend.academy.linktracker.ai.summarization;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HuggingFaceSummaryResponse(
        @JsonProperty("summary_text") String summaryText) {}
