package backend.academy.linktracker.scrapper.dto.github;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubRepositoryResponse(
        String fullName, @JsonProperty("updated_at") String updatedAt, String pushedAt) {}
