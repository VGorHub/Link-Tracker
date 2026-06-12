package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.LinkResponse;
import backend.academy.linktracker.api.dto.ListLinksResponse;
import backend.academy.linktracker.api.dto.ListSourcesResponse;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.link.LinkParserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
public class LinksController {

    private static final String TG_CHAT_ID_HEADER = "Tg-Chat-Id";

    private final LinkService linkService;
    private final LinkParserService linkParserService;

    @GetMapping
    public ListLinksResponse getAllLinks(
            @RequestHeader(TG_CHAT_ID_HEADER) long chatId, @RequestParam(required = false) String tag) {
        return linkService.getAllLinks(chatId, tag);
    }

    @GetMapping("/sources")
    public ListSourcesResponse getSupportedSources() {
        return new ListSourcesResponse(linkParserService.describeSources());
    }

    @PostMapping
    public LinkResponse addLink(
            @RequestHeader(TG_CHAT_ID_HEADER) long chatId, @Valid @RequestBody AddLinkRequest request) {
        return linkService.addLink(chatId, request);
    }

    @DeleteMapping
    public LinkResponse removeLink(
            @RequestHeader(TG_CHAT_ID_HEADER) long chatId, @Valid @RequestBody RemoveLinkRequest request) {
        return linkService.removeLink(chatId, request);
    }
}
