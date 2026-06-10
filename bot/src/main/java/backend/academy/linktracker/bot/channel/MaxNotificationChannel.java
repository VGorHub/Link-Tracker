package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.properties.MaxProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaxNotificationChannel implements NotificationChannel {

    private static final String CHANNEL_NAME = "max";

    private final MaxApiClient maxApiClient;
    private final MaxProperties maxProperties;

    @Override
    public String name() {
        return CHANNEL_NAME;
    }

    @Override
    public boolean enabled() {
        return maxProperties.isEnabled();
    }

    @Override
    public void sendMessage(long chatId, String message) {
        maxApiClient.sendMessage(chatId, message);
    }
}
