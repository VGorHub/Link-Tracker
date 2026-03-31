package backend.academy.linktracker.scrapper.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {
    private long chatId;
    private long linkId;
    private List<String> tags;
}
