package backend.academy.linktracker.scrapper.entity.orm;

import backend.academy.linktracker.scrapper.model.LinkSource;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "link")
@Getter
@Setter
public class OrmLinkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "url", nullable = false, unique = true)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    private LinkSource sourceType;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Column(name = "last_updated_at")
    private Instant lastUpdatedAt;

    @Column(name = "last_snapshot")
    private String lastSnapshot;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
