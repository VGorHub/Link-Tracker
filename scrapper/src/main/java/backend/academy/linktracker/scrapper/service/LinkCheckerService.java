package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.service.checker.LinkSourceChecker;
import backend.academy.linktracker.scrapper.service.link.LinkParserService;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LinkCheckerService {

    private final LinkParserService linkParserService;
    private final Map<LinkSource, LinkSourceChecker> checkersBySource;

    public LinkCheckerService(LinkParserService linkParserService, List<LinkSourceChecker> checkers) {
        this.linkParserService = linkParserService;
        this.checkersBySource = new EnumMap<>(LinkSource.class);
        for (LinkSourceChecker checker : checkers) {
            checkersBySource.put(checker.source(), checker);
        }
    }

    public Link prepareNewLink(long id, String url) {
        LinkSource source = linkParserService.detectSource(url);
        return new Link(id, url, source, null, null);
    }

    public LinkCheckResult check(Link link) {
        ParsedLink parsedLink = linkParserService.parse(link.getUrl());
        LinkSourceChecker checker = checkersBySource.get(parsedLink.source());
        if (checker == null) {
            throw new IllegalStateException("No checker registered for source: " + parsedLink.source());
        }

        return checker.check(link.getLastSnapshot(), parsedLink);
    }
}
