package backend.academy.linktracker.scrapper.exception;

public class ChatAlreadyRegisteredException extends RuntimeException {

    public ChatAlreadyRegisteredException(long chatId) {
        super("Чат с id " + chatId + " уже зарегистрирован.");
    }
}
