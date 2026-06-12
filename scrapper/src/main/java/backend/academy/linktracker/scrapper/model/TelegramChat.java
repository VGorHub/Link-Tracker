package backend.academy.linktracker.scrapper.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TelegramChat {
    private long id;
    private ChatChannel channel = ChatChannel.TELEGRAM;
}
