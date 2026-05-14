package backend.academy.linktracker.scrapper.service;

import static org.mockito.Mockito.verify;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.client.BotClient;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HttpLinkUpdateSenderTest {

    @Mock
    private BotClient botClient;

    @InjectMocks
    private HttpLinkUpdateSender sender;

    @Test
    void shouldDelegateLinkUpdateToBotClient() {
        LinkUpdateRequest request = new LinkUpdateRequest(
                42L, "https://github.com/example/repo", "repository updated", List.of(123456789L));

        sender.sendUpdate(request);

        verify(botClient).sendUpdate(request);
    }
}
