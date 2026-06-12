package backend.academy.linktracker.bot.service;

import static backend.academy.linktracker.bot.messages.BotMessages.INVALID_LINK_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_ALREADY_TRACKED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_NOT_FOUND_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_TRACKED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.LINK_UNTRACKED_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.NO_ACTIVE_DIALOG_FALLBACK_RESPONSE;
import static backend.academy.linktracker.bot.messages.BotMessages.TRACK_TAGS_REQUEST;
import static backend.academy.linktracker.bot.messages.BotMessages.UNSUPPORTED_LINK_RESPONSE;

import backend.academy.linktracker.api.dto.AddLinkRequest;
import backend.academy.linktracker.api.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import backend.academy.linktracker.bot.model.DialogSession;
import backend.academy.linktracker.bot.model.DialogState;
import backend.academy.linktracker.bot.repository.DialogSessionRepository;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DialogMessageService {

    private static final String TAGS_SKIP_SYMBOL = "-";
    private static final String TAGS_SEPARATOR = ",";

    private final DialogSessionRepository dialogSessionRepository;
    private final ScrapperClient scrapperClient;

    public SendMessage handle(long chatId, String text) {
        DialogSession session = dialogSessionRepository.findByChatId(chatId).orElse(null);

        if (session == null) {
            return new SendMessage(chatId, NO_ACTIVE_DIALOG_FALLBACK_RESPONSE);
        }

        return switch (session.getState()) {
            case WAITING_TRACK_LINK -> handleTrackLink(chatId, session, text);
            case WAITING_TRACK_TAGS -> handleTrackTags(chatId, session, text);
            case WAITING_UNTRACK_LINK -> handleUntrackLink(chatId, text);
        };
    }

    private SendMessage handleTrackLink(long chatId, DialogSession session, String text) {
        String link = text.trim();

        if (!isValidUrl(link)) {
            return new SendMessage(chatId, INVALID_LINK_RESPONSE);
        }

        session.setPendingLink(link);
        session.setState(DialogState.WAITING_TRACK_TAGS);
        dialogSessionRepository.save(session);

        return new SendMessage(chatId, TRACK_TAGS_REQUEST);
    }

    private SendMessage handleTrackTags(long chatId, DialogSession session, String text) {
        String link = session.getPendingLink();
        List<String> tags = parseTags(text);

        try {
            scrapperClient.addLink(chatId, new AddLinkRequest(link).tags(tags));
            dialogSessionRepository.deleteByChatId(chatId);
            return new SendMessage(chatId, LINK_TRACKED_RESPONSE);
        } catch (ScrapperClientException exception) {
            dialogSessionRepository.deleteByChatId(chatId);

            if (exception.getStatusCode() == 400) {
                return new SendMessage(chatId, UNSUPPORTED_LINK_RESPONSE);
            }

            if (exception.getStatusCode() == 409) {
                return new SendMessage(chatId, LINK_ALREADY_TRACKED_RESPONSE);
            }

            if (exception.getStatusCode() == 404) {
                return new SendMessage(chatId, "Чат не зарегистрирован. Используйте /start.");
            }

            return new SendMessage(chatId, "Не удалось добавить ссылку. Попробуйте позже.");
        }
    }

    private SendMessage handleUntrackLink(long chatId, String text) {
        String link = text.trim();

        if (!isValidUrl(link)) {
            return new SendMessage(chatId, INVALID_LINK_RESPONSE);
        }

        try {
            scrapperClient.removeLink(chatId, new RemoveLinkRequest(link));
            dialogSessionRepository.deleteByChatId(chatId);
            return new SendMessage(chatId, LINK_UNTRACKED_RESPONSE);
        } catch (ScrapperClientException exception) {
            dialogSessionRepository.deleteByChatId(chatId);

            if (exception.getStatusCode() == 404) {
                return new SendMessage(chatId, LINK_NOT_FOUND_RESPONSE);
            }

            return new SendMessage(chatId, "Не удалось удалить ссылку. Попробуйте позже.");
        }
    }

    private List<String> parseTags(String text) {
        String normalizedText = text.trim();

        if (normalizedText.isEmpty() || normalizedText.equals(TAGS_SKIP_SYMBOL)) {
            return List.of();
        }

        return Arrays.stream(normalizedText.split(TAGS_SEPARATOR))
                .map(String::trim)
                .filter(tag -> !tag.isEmpty())
                .distinct()
                .toList();
    }

    private boolean isValidUrl(String value) {
        try {
            URI uri = URI.create(value);
            return uri.getScheme() != null
                    && (uri.getScheme().equals("http") || uri.getScheme().equals("https"))
                    && uri.getHost() != null;
        } catch (IllegalArgumentException _) {
            return false;
        }
    }
}
