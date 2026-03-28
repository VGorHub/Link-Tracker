package backend.academy.linktracker.scrapper.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Link {
    private long id;
    private String url;
    private LinkSource source;
    private String lastSnapshot;
    private Instant lastCheckedAt;
}
