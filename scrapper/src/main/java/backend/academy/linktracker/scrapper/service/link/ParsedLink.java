package backend.academy.linktracker.scrapper.service.link;

import backend.academy.linktracker.scrapper.model.LinkSource;

public sealed interface ParsedLink permits GithubParsedLink, StackoverflowParsedLink, TusurParsedLink {

    LinkSource source();
}
