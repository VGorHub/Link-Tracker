package backend.academy.linktracker.scrapper.dto.github;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubIssueResponse(
        long id,
        String title,
        String body,
        @JsonProperty("created_at") String createdAt,
        GithubUserResponse user,
        @JsonProperty("pull_request") Object pullRequest) {

    public boolean isPullRequest() {
        return pullRequest != null;
    }
}
