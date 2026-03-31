package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;

public interface LinkSourceChecker {

    LinkSource source();

    LinkCheckResult check(String previousSnapshot, ParsedLink parsedLink);
}
