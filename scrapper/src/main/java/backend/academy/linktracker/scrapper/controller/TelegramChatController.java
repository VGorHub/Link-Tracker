package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.model.ChatChannel;
import backend.academy.linktracker.scrapper.service.TelegramChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tg-chat")
@RequiredArgsConstructor
public class TelegramChatController {

    private final TelegramChatService telegramChatService;

    @PostMapping("/{id}")
    public ResponseEntity<Void> registerChat(
            @PathVariable("id") long chatId,
            @RequestHeader(name = "Channel", defaultValue = "TELEGRAM") ChatChannel channel) {
        telegramChatService.register(chatId, channel);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable("id") long chatId) {
        telegramChatService.delete(chatId);
        return ResponseEntity.ok().build();
    }
}
