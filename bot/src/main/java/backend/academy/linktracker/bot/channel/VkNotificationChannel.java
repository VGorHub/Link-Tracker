package backend.academy.linktracker.bot.channel;

import backend.academy.linktracker.bot.properties.VkProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VkNotificationChannel implements NotificationChannel {

    private static final String CHANNEL_NAME = "vk";

    private final VkApiClient vkApiClient;
    private final VkProperties vkProperties;

    @Override
    public String name() {
        return CHANNEL_NAME;
    }

    @Override
    public boolean enabled() {
        return vkProperties.isEnabled() && vkProperties.hasToken();
    }

    @Override
    public void sendMessage(long chatId, String message) {
        vkApiClient.sendMessage(chatId, message);
    }
}
