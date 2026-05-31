package backend.academy.linktracker.scrapper.model;

public record LinkCheckResult(String snapshot, String description, boolean updated, String author) {}
