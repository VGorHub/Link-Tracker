package backend.academy.linktracker.bot.channel;

public interface NotificationChannel {

    String name();

    boolean enabled();

    void sendMessage(long chatId, String message);
}
