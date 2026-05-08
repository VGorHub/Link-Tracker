package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.service.link.GithubParsedLink;
import java.net.URI;
import org.springframework.web.util.UriComponentsBuilder;

final class ClientUriHelper {

    private static final String GITHUB_REPOSITORY_PATH = "/repos/{owner}/{repo}";
    private static final String GITHUB_ISSUES_PATH = GITHUB_REPOSITORY_PATH + "/issues";
    private static final String STACKOVERFLOW_QUESTIONS_PATH = "/questions/{id}";
    private static final String STACKOVERFLOW_ANSWERS_PATH = STACKOVERFLOW_QUESTIONS_PATH + "/answers";
    private static final String STACKOVERFLOW_COMMENTS_PATH = STACKOVERFLOW_QUESTIONS_PATH + "/comments";

    private ClientUriHelper() {}

    static URI githubRepository(GithubParsedLink parsedLink) {
        return UriComponentsBuilder.fromPath(GITHUB_REPOSITORY_PATH)
                .buildAndExpand(parsedLink.owner(), parsedLink.repository())
                .toUri();
    }

    static URI githubLatestIssueOrPullRequest(GithubParsedLink parsedLink) {
        return UriComponentsBuilder.fromPath(GITHUB_ISSUES_PATH)
                .queryParam("sort", "created")
                .queryParam("direction", "desc")
                .queryParam("per_page", 1)
                .queryParam("state", "all")
                .buildAndExpand(parsedLink.owner(), parsedLink.repository())
                .toUri();
    }

    static URI stackoverflowQuestion(long questionId, StackoverflowProperties properties) {
        return withDefaultStackoverflowParams(STACKOVERFLOW_QUESTIONS_PATH, "default", properties)
                .buildAndExpand(questionId)
                .toUri();
    }

    static URI stackoverflowLatestAnswer(long questionId, StackoverflowProperties properties) {
        return withLatestStackoverflowActivityParams(
                        withDefaultStackoverflowParams(STACKOVERFLOW_ANSWERS_PATH, "withbody", properties))
                .buildAndExpand(questionId)
                .toUri();
    }

    static URI stackoverflowLatestComment(long questionId, StackoverflowProperties properties) {
        return withLatestStackoverflowActivityParams(
                        withDefaultStackoverflowParams(STACKOVERFLOW_COMMENTS_PATH, "withbody", properties))
                .buildAndExpand(questionId)
                .toUri();
    }

    private static UriComponentsBuilder withDefaultStackoverflowParams(
            String path, String filter, StackoverflowProperties properties) {
        return UriComponentsBuilder.fromPath(path)
                .queryParam("site", "stackoverflow")
                .queryParam("key", properties.getKey())
                .queryParam("access_token", properties.getAccessToken())
                .queryParam("filter", filter);
    }

    private static UriComponentsBuilder withLatestStackoverflowActivityParams(UriComponentsBuilder uriBuilder) {
        return uriBuilder
                .queryParam("sort", "creation")
                .queryParam("order", "desc")
                .queryParam("pagesize", 1);
    }
}
