package backend.academy.linktracker.ai.summarization;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HuggingFaceRequest(String inputs, Parameters parameters) {

    public record Parameters(
            @JsonProperty("max_length") int maxLength,
            @JsonProperty("min_length") int minLength) {}
}
