package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.configuration.cache.CacheNames;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import io.micrometer.core.annotation.Timed;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Timed(
        value = "request_duration_ms_total",
        extraTags = {"scope", "database", "scope_type", "link"},
        histogram = true)
public class LinkService {

    private final TelegramChatService telegramChatService;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkCheckerService linkCheckerService;

    @Transactional
    @Cacheable(cacheNames = CacheNames.LINKS_BY_CHAT, key = "#chatId", condition = "#tag == null || #tag.isBlank()")
    public ListLinksResponse getAllLinks(long chatId, String tag) {
        telegramChatService.validateRegistered(chatId);

        List<LinkResponse> links = subscriptionRepository.findTrackedLinksByChatId(chatId).stream()
                .filter(trackedLink -> matchesTag(trackedLink, tag))
                .map(this::toResponse)
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.LINKS_BY_CHAT, key = "#chatId")
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        telegramChatService.validateRegistered(chatId);

        Link link = Objects.requireNonNull(linkRepository
                .findByUrl(request.getLink())
                .orElseGet(() -> linkRepository.save(linkCheckerService.prepareNewLink(request.getLink()))));

        if (hasSubscription(chatId, link)) {
            throw new LinkAlreadyExistsException(request.getLink());
        }

        Subscription subscription = new Subscription(chatId, link.getId(), normalizeTags(request.getTags()));
        subscriptionRepository.save(subscription);

        return toResponse(link, subscription);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.LINKS_BY_CHAT, key = "#chatId")
    public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
        telegramChatService.validateRegistered(chatId);

        Link link = linkRepository
                .findByUrl(request.getLink())
                .orElseThrow(() -> new LinkNotFoundException(request.getLink()));

        Subscription subscription = subscriptionRepository
                .findByChatIdAndLinkId(chatId, link.getId())
                .orElseThrow(() -> new LinkNotFoundException(request.getLink()));

        subscriptionRepository.deleteByChatIdAndLinkId(chatId, link.getId());
        if (subscriptionRepository.findAllByLinkId(link.getId()).isEmpty()) {
            linkRepository.deleteById(link.getId());
        }

        return toResponse(link, subscription);
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }

        return tags.stream()
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList();
    }

    private LinkResponse toResponse(Link link, Subscription subscription) {
        return new LinkResponse(link.getId(), link.getUrl()).tags(subscription.getTags());
    }

    private LinkResponse toResponse(TrackedLink trackedLink) {
        return new LinkResponse(trackedLink.id(), trackedLink.url()).tags(trackedLink.tags());
    }

    private boolean matchesTag(TrackedLink trackedLink, String tag) {
        if (tag == null || tag.isBlank()) {
            return true;
        }

        return trackedLink.tags().contains(tag.trim());
    }

    private boolean hasSubscription(long chatId, Link link) {
        return link != null
                && subscriptionRepository
                        .findByChatIdAndLinkId(chatId, link.getId())
                        .isPresent();
    }
}
