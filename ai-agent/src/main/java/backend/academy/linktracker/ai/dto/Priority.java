package backend.academy.linktracker.ai.dto;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    public static Priority max(Priority first, Priority second) {
        return first.ordinal() >= second.ordinal() ? first : second;
    }
}
