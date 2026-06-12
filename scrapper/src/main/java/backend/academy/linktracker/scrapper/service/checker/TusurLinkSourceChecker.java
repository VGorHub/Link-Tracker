package backend.academy.linktracker.scrapper.service.checker;

import backend.academy.linktracker.scrapper.client.TusurClient;
import backend.academy.linktracker.scrapper.exception.ExternalClientException;
import backend.academy.linktracker.scrapper.model.LinkCheckResult;
import backend.academy.linktracker.scrapper.model.LinkSource;
import backend.academy.linktracker.scrapper.properties.TusurProperties;
import backend.academy.linktracker.scrapper.service.UpdateDescriptionFormatter;
import backend.academy.linktracker.scrapper.service.link.ParsedLink;
import backend.academy.linktracker.scrapper.service.link.TusurParsedLink;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TusurLinkSourceChecker implements LinkSourceChecker {

    private static final Pattern NEWS_LINK_PATTERN = Pattern.compile(
            "<a[^>]+href=\"(?:https?://(?:www\\.)?tusur\\.ru)?"
                    + "(/ru/novosti-i-meropriyatiya/[^\"]*?/prosmotr/-/(?:novost|sobytie)-[^\"]+)\"[^>]*>(.*?)</a>",
            Pattern.DOTALL);

    private static final Pattern SCRIPT_PATTERN =
            Pattern.compile("<(script|style|noscript)[^>]*>.*?</\\1>", Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    private static final Pattern META_PATTERN = Pattern.compile("<meta[^>]*>", Pattern.CASE_INSENSITIVE);

    private static final String NO_CHANGES_DESCRIPTION = "Изменений на странице ТУСУР не найдено.";
    private static final String CONTENT_CHANGED_DESCRIPTION = "Содержимое страницы ТУСУР обновлено.";
    private static final String CONTENT_SNAPSHOT_PREFIX = "hash:";
    private static final String SNAPSHOT_SEPARATOR = "\n";

    private final TusurClient tusurClient;
    private final TusurProperties tusurProperties;

    @Override
    public LinkSource source() {
        return LinkSource.TUSUR;
    }

    @Override
    public LinkCheckResult check(String previousSnapshot, ParsedLink parsedLink) {
        TusurParsedLink tusurParsedLink = (TusurParsedLink) parsedLink;
        String page = tusurClient
                .getPage(tusurParsedLink)
                .orElseThrow(() -> new ExternalClientException("ТУСУР вернул пустой ответ."));

        Map<String, String> newsTitlesByPath = extractNews(page);
        if (!newsTitlesByPath.isEmpty()) {
            return checkNews(previousSnapshot, newsTitlesByPath);
        }

        return checkPageContent(previousSnapshot, page);
    }

    private Map<String, String> extractNews(String page) {
        Matcher matcher = NEWS_LINK_PATTERN.matcher(page);
        Map<String, String> titlesByPath = new LinkedHashMap<>();
        while (matcher.find()) {
            String path = matcher.group(1);
            String title = matcher.group(2).replaceAll("<[^>]*>", " ").trim();
            titlesByPath.merge(path, title, (existing, added) -> existing.isBlank() ? added : existing);
        }

        return titlesByPath;
    }

    private LinkCheckResult checkNews(String previousSnapshot, Map<String, String> newsTitlesByPath) {
        String snapshot = newsTitlesByPath.keySet().stream().sorted().collect(Collectors.joining(SNAPSHOT_SEPARATOR));

        if (previousSnapshot == null || previousSnapshot.isBlank()) {
            return new LinkCheckResult(snapshot, NO_CHANGES_DESCRIPTION, false, null);
        }

        Set<String> previousPaths = Set.of(previousSnapshot.split(SNAPSHOT_SEPARATOR));
        List<String> newPaths = newsTitlesByPath.keySet().stream()
                .filter(path -> !previousPaths.contains(path))
                .toList();

        if (newPaths.isEmpty()) {
            return new LinkCheckResult(snapshot, NO_CHANGES_DESCRIPTION, false, null);
        }

        String latestPath = newPaths.getFirst();
        String description = UpdateDescriptionFormatter.formatTusurNews(
                newsTitlesByPath.get(latestPath), tusurProperties.getBaseUrl() + latestPath);

        return new LinkCheckResult(snapshot, description, true, null);
    }

    private LinkCheckResult checkPageContent(String previousSnapshot, String page) {
        String snapshot = CONTENT_SNAPSHOT_PREFIX + DigestUtils.sha256Hex(normalizeContent(page));
        boolean updated = previousSnapshot != null && !previousSnapshot.isBlank() && !previousSnapshot.equals(snapshot);
        String description = updated ? CONTENT_CHANGED_DESCRIPTION : NO_CHANGES_DESCRIPTION;

        return new LinkCheckResult(snapshot, description, updated, null);
    }

    private String normalizeContent(String page) {
        String withoutScripts = SCRIPT_PATTERN.matcher(page).replaceAll(" ");
        String withoutMeta = META_PATTERN.matcher(withoutScripts).replaceAll(" ");
        String withoutTags = withoutMeta.replaceAll("<[^>]*>", " ");
        return withoutTags.replaceAll("\\s+", " ").trim();
    }
}
