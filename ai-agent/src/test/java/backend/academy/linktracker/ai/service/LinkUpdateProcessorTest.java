package backend.academy.linktracker.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.ai.dto.ProcessedLinkUpdate;
import backend.academy.linktracker.ai.dto.RawLinkUpdate;
import backend.academy.linktracker.ai.filter.UpdateFilter;
import backend.academy.linktracker.ai.kafka.ProcessedLinkUpdatePublisher;
import backend.academy.linktracker.ai.properties.AiAgentProperties;
import backend.academy.linktracker.ai.summarization.Summarizer;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateProcessorTest {

    private static final int THRESHOLD = 20;

    @Mock
    private UpdateFilter updateFilter;

    @Mock
    private Summarizer summarizer;

    @Mock
    private ProcessedLinkUpdatePublisher publisher;

    private LinkUpdateProcessor processor;

    @BeforeEach
    void setUp() {
        AiAgentProperties properties = new AiAgentProperties();
        properties.getSummarization().setThreshold(THRESHOLD);
        processor = new LinkUpdateProcessor(updateFilter, summarizer, publisher, properties);
    }

    @Test
    void shouldSummarizeWhenTextExceedsThreshold() {
        String longText = "x".repeat(THRESHOLD + 1);
        RawLinkUpdate update = new RawLinkUpdate(1L, longText, "Vova", List.of(1L));
        when(updateFilter.accept(update)).thenReturn(true);
        when(summarizer.summarize(longText)).thenReturn("краткое содержание");

        processor.process(update);

        ArgumentCaptor<ProcessedLinkUpdate> captor = ArgumentCaptor.forClass(ProcessedLinkUpdate.class);
        verify(publisher).publish(captor.capture());
        assertEquals("краткое содержание", captor.getValue().description());
    }

    @Test
    void shouldNotSummarizeShortText() {
        String shortText = "x".repeat(THRESHOLD);
        RawLinkUpdate update = new RawLinkUpdate(1L, shortText, "Vova", List.of(1L));
        when(updateFilter.accept(update)).thenReturn(true);

        processor.process(update);

        verify(summarizer, never()).summarize(shortText);
        ArgumentCaptor<ProcessedLinkUpdate> captor = ArgumentCaptor.forClass(ProcessedLinkUpdate.class);
        verify(publisher).publish(captor.capture());
        assertEquals(shortText, captor.getValue().description());
    }

    @Test
    void shouldDropFilteredUpdate() {
        RawLinkUpdate update = new RawLinkUpdate(1L, "x".repeat(THRESHOLD + 1), "bot-user", List.of(1L));
        when(updateFilter.accept(update)).thenReturn(false);

        processor.process(update);

        verifyNoInteractions(summarizer, publisher);
    }
}
