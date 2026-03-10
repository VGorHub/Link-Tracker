package backend.academy.linktracker.bot.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DialogSession {
    private long chatId;
    private DialogState state;
    private String pendingLink;
}
