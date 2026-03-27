package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.service.LinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
public class LinksController {

    private static final String TG_CHAT_ID_HEADER = "Tg-Chat-Id";

    private final LinkService linkService;

    @GetMapping
    public ListLinksResponse getAllLinks(@RequestHeader(TG_CHAT_ID_HEADER) long chatId) {
        return linkService.getAllLinks(chatId);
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
