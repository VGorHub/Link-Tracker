package backend.academy.linktracker.scrapper.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.scrapper.properties.RateLimitProperties;
import jakarta.servlet.FilterChain;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    private static final String IP_A = "203.0.113.1";
    private static final String IP_B = "203.0.113.2";

    @Test
    void shouldAllowRequestsWithinLimit() throws Exception {
        RateLimitFilter filter = filter(2);
        FilterChain chain = mock(FilterChain.class);

        assertEquals(HttpStatus.OK.value(), call(filter, chain, IP_A).getStatus());
        assertEquals(HttpStatus.OK.value(), call(filter, chain, IP_A).getStatus());

        verify(chain, times(2)).doFilter(any(), any());
    }

    @Test
    void shouldReturnTooManyRequestsWhenLimitExceeded() throws Exception {
        RateLimitFilter filter = filter(2);
        FilterChain chain = mock(FilterChain.class);

        call(filter, chain, IP_A);
        call(filter, chain, IP_A);
        MockHttpServletResponse exceeded = call(filter, chain, IP_A);

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), exceeded.getStatus());
        verify(chain, times(2)).doFilter(any(), any());
    }

    @Test
    void shouldTrackLimitsPerClientIpSeparately() throws Exception {
        RateLimitFilter filter = filter(2);
        FilterChain chain = mock(FilterChain.class);

        call(filter, chain, IP_A);
        call(filter, chain, IP_A);
        MockHttpServletResponse blockedForA = call(filter, chain, IP_A);
        MockHttpServletResponse allowedForB = call(filter, chain, IP_B);

        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), blockedForA.getStatus());
        assertEquals(HttpStatus.OK.value(), allowedForB.getStatus());
    }

    @Test
    void shouldApplyCapacityFromConfiguration() throws Exception {
        RateLimitFilter filter = filter(1);
        FilterChain chain = mock(FilterChain.class);

        MockHttpServletResponse allowed = call(filter, chain, IP_A);
        MockHttpServletResponse blocked = call(filter, chain, IP_A);

        assertEquals(HttpStatus.OK.value(), allowed.getStatus());
        assertEquals(HttpStatus.TOO_MANY_REQUESTS.value(), blocked.getStatus());
        verify(chain, times(1)).doFilter(any(), any());
    }

    private static MockHttpServletResponse call(RateLimitFilter filter, FilterChain chain, String ip) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/links");
        request.addHeader("X-Forwarded-For", ip);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    private static RateLimitFilter filter(long capacity) {
        RateLimitProperties properties = new RateLimitProperties();
        properties.setEnabled(true);
        properties.setCapacity(capacity);
        properties.setRefillTokens(capacity);
        properties.setRefillPeriod(Duration.ofHours(1));
        return new RateLimitFilter(properties);
    }
}
