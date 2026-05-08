package backend.academy.linktracker.scrapper.configuration.persistence;

public final class PersistenceAccessType {

    public static final String PROPERTY = "app.database.access-type";
    public static final String SQL = "SQL";
    public static final String ORM = "ORM";
    public static final String IN_MEMORY = "IN_MEMORY";

    private PersistenceAccessType() {}
}
