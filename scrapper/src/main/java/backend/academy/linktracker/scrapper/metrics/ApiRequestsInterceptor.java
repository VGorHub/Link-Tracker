package backend.academy.linktracker.scrapper.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@NullMarked
@RequiredArgsConstructor
public class ApiRequestsInterceptor implements HandlerInterceptor {

    private static final String METRIC_NAME = "api_requests";
    private static final String SOURCE_TAG = "source";
    private static final String SOURCE_HEADER = "X-Source";
    private static final String UNKNOWN_SOURCE = "unknown";

    private final MeterRegistry meterRegistry;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String source = request.getHeader(SOURCE_HEADER);
        meterRegistry
                .counter(METRIC_NAME, SOURCE_TAG, StringUtils.hasText(source) ? source : UNKNOWN_SOURCE)
                .increment();
        return true;
    }
}
