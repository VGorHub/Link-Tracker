package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.TelegramApiClient;
import backend.academy.linktracker.bot.properties.TelegramProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TelegramNotificationChannel implements NotificationChannel {

    private static final String CHANNEL_NAME = "telegram";

    private final TelegramApiClient telegramApiClient;
    private final TelegramProperties telegramProperties;

    @Override
    public String name() {
        return CHANNEL_NAME;
    }

    @Override
    public boolean enabled() {
        return telegramProperties.isEnabled();
    }

    @Override
    public void sendMessage(long chatId, String message) {
        telegramApiClient.sendMessage(chatId, message);
    }
}
