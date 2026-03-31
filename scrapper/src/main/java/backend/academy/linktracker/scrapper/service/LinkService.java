package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final TelegramChatService telegramChatService;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final LinkCheckerService linkCheckerService;

    public ListLinksResponse getAllLinks(long chatId) {
        return getAllLinks(chatId, null);
    }

    public ListLinksResponse getAllLinks(long chatId, String tag) {
        telegramChatService.validateRegistered(chatId);

        List<LinkResponse> links = subscriptionRepository.findAllByChatId(chatId).stream()
                .filter(subscription -> matchesTag(subscription, tag))
                .map(this::toResponse)
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    @Transactional
    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        telegramChatService.validateRegistered(chatId);

        Link link = linkRepository.findByUrl(request.getLink()).orElse(null);
        if (hasSubscription(chatId, link)) {
            throw new LinkAlreadyExistsException(request.getLink());
        }

        if (link == null) {
            link = linkCheckerService.prepareNewLink(request.getLink());
            link = linkRepository.save(link);
        }

        Subscription subscription = new Subscription(chatId, link.getId(), normalizeTags(request.getTags()));
        subscriptionRepository.save(subscription);

        return toResponse(subscription);
    }

    @Transactional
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

    private LinkResponse toResponse(Subscription subscription) {
        Link link = linkRepository
                .findById(subscription.getLinkId())
                .orElseThrow(() -> new IllegalStateException(
                        "Link %d not found for subscription".formatted(subscription.getLinkId())));

        return toResponse(link, subscription);
    }

    private LinkResponse toResponse(Link link, Subscription subscription) {
        return new LinkResponse(link.getId(), link.getUrl()).tags(subscription.getTags());
    }

    private boolean matchesTag(Subscription subscription, String tag) {
        if (tag == null || tag.isBlank()) {
            return true;
        }

        return subscription.getTags() != null && subscription.getTags().contains(tag.trim());
    }

    private boolean hasSubscription(long chatId, Link link) {
        return link != null
                && subscriptionRepository
                        .findByChatIdAndLinkId(chatId, link.getId())
                        .isPresent();
    }
}
