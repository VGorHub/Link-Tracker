package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.LinkSubscriptionRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final TelegramChatService telegramChatService;
    private final LinkRepository linkRepository;
    private final LinkSubscriptionRepository linkSubscriptionRepository;
    private final LinkCheckerService linkCheckerService;

    private final AtomicLong idGenerator = new AtomicLong(0);

    public ListLinksResponse getAllLinks(long chatId) {
        telegramChatService.validateRegistered(chatId);

        List<LinkResponse> links = linkRepository.findAllByChatId(chatId).stream()
                .map(this::toResponse)
                .toList();

        return new ListLinksResponse(links, links.size());
    }

    public LinkResponse addLink(long chatId, AddLinkRequest request) {
        telegramChatService.validateRegistered(chatId);

        if (linkRepository.findByChatIdAndUrl(chatId, request.link()).isPresent()) {
            throw new LinkAlreadyExistsException(request.link());
        }

        TrackedLink trackedLink = linkCheckerService.prepareNewTrackedLink(
                idGenerator.incrementAndGet(), request.link(), normalizeTags(request.tags()));

        TrackedLink saved = linkRepository.save(chatId, trackedLink);
        linkSubscriptionRepository.addSubscription(saved.getId(), chatId);

        return toResponse(saved);
    }

    public LinkResponse removeLink(long chatId, RemoveLinkRequest request) {
        telegramChatService.validateRegistered(chatId);

        TrackedLink removed = linkRepository
                .remove(chatId, request.link())
                .orElseThrow(() -> new LinkNotFoundException(request.link()));

        linkSubscriptionRepository.removeSubscription(removed.getId(), chatId);
        return toResponse(removed);
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }

        return tags.stream()
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList();
    }

    private LinkResponse toResponse(TrackedLink trackedLink) {
        return new LinkResponse(trackedLink.getId(), trackedLink.getUrl(), trackedLink.getTags());
    }
}
