package backend.academy.linktracker.bot.messages;

import lombok.experimental.UtilityClass;

@UtilityClass
public class BotMessages {

    public static final String TRACK_LINK_REQUEST = "Отправьте ссылку для отслеживания.";
    public static final String TRACK_TAGS_REQUEST =
            "Отправьте теги через запятую. Пустое сообщение или '-' пропустит этот шаг.";
    public static final String UNTRACK_LINK_REQUEST = "Отправьте ссылку, которую нужно перестать отслеживать.";

    public static final String INVALID_LINK_RESPONSE = "Некорректная ссылка. Отправьте корректный URL.";
    public static final String UNSUPPORTED_LINK_RESPONSE =
            "Ссылка не поддерживается. Команда /sources покажет список поддерживаемых ресурсов.";
    public static final String LINK_ALREADY_TRACKED_RESPONSE = "Ссылка уже отслеживается.";
    public static final String LINK_TRACKED_RESPONSE = "Ссылка добавлена в список отслеживания.";
    public static final String LINK_NOT_FOUND_RESPONSE = "Эта ссылка не отслеживается.";
    public static final String LINK_UNTRACKED_RESPONSE = "Ссылка удалена из списка отслеживания.";

    public static final String EMPTY_LIST_RESPONSE = "Список отслеживаемых ссылок пуст.";
    public static final String LIST_HEADER = "Отслеживаемые ссылки:\n";

    public static final String CANCEL_RESPONSE = "Текущее действие отменено.";
    public static final String NO_ACTIVE_DIALOG_RESPONSE = "Нет активного действия для отмены.";
    public static final String NO_ACTIVE_DIALOG_FALLBACK_RESPONSE = "Нет активного действия. Используйте /help.";

    public static final String START_DESCRIPTION = "Начать работу";
    public static final String START_RESPONSE =
            "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
    public static final String ALREADY_REGISTERED_RESPONSE =
            "Вы уже зарегистрированы. Используйте /help, чтобы посмотреть доступные команды.";

    public static final String LINK_UPDATE_TEMPLATE =
            "Обновление по отслеживаемой ссылке%n%nСсылка: %s%nОписание: %s%n";

    public static final String LINK_UPDATE_PROCESSED_TEMPLATE =
            "Обновление по отслеживаемой ссылке%n%nПриоритет: %s%nСсылка: %s%nОписание: %s%n";

    public static final String LINK_UPDATE_DEFAULT_DESCRIPTION = "Обнаружены изменения.";

    public static final String SOURCES_DESCRIPTION = "Поддерживаемые ресурсы";
    public static final String SOURCES_HEADER = "Поддерживаемые ресурсы:\n";
    public static final String SOURCES_ITEM_TEMPLATE = "• %s — %s%n  Пример: %s%n";
    public static final String SOURCES_UNAVAILABLE_RESPONSE =
            "Не удалось получить список поддерживаемых ресурсов. Попробуйте позже.";
}
