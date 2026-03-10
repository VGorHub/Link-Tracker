package backend.academy.linktracker.scrapper.model;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TrackedLink {
    private long id;
    private String url;
    private List<String> tags;
    private LinkSource source;
    private String lastSnapshot;
    private Instant lastCheckedAt;
}
