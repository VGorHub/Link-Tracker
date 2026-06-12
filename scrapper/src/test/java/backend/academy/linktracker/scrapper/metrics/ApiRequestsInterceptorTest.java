package backend.academy.linktracker.scrapper.metrics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ApiRequestsInterceptorTest {

    private final SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
    private final ApiRequestsInterceptor interceptor = new ApiRequestsInterceptor(meterRegistry);

    @Test
    void shouldCountRequestWithSourceHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Source", "bot");

        boolean result = interceptor.preHandle(request, new MockHttpServletResponse(), new Object());

        assertTrue(result);
        assertEquals(1.0, meterRegistry.counter("api_requests", "source", "bot").count());
    }

    @Test
    void shouldCountRequestWithoutSourceHeaderAsUnknown() {
        boolean result =
                interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());

        assertTrue(result);
        assertEquals(
                1.0, meterRegistry.counter("api_requests", "source", "unknown").count());
    }
}
