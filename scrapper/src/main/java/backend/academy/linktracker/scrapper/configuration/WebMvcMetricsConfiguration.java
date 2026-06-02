package backend.academy.linktracker.scrapper.configuration;

import backend.academy.linktracker.scrapper.metrics.ApiRequestsInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcMetricsConfiguration implements WebMvcConfigurer {

    private final ApiRequestsInterceptor apiRequestsInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(apiRequestsInterceptor)
                .addPathPatterns("/links", "/links/**", "/tg-chat", "/tg-chat/**");
    }
}
