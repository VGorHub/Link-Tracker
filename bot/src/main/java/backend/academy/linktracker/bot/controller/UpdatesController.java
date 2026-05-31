package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.bot.service.LinkUpdateNotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @deprecated Деактивирован после интеграции AI Agent: уведомления идут через Kafka
 *     link.processed-updates. Оставлен для примера LinkUpdateRequest по HTTP от прямого транспорта
 *     scrapper->bot (fallback).
 */
@Deprecated(forRemoval = false)
@RestController
@RequiredArgsConstructor
public class UpdatesController {

    private final LinkUpdateNotificationService linkUpdateNotificationService;

    @PostMapping("/updates")
    @SuppressWarnings("deprecation")
    public ResponseEntity<Void> handleUpdate(@Valid @RequestBody LinkUpdateRequest request) {
        linkUpdateNotificationService.notifyChats(request);
        return ResponseEntity.ok().build();
    }
}
