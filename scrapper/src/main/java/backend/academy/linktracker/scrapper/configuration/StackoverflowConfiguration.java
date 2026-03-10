package backend.academy.linktracker.scrapper.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class StackoverflowConfiguration {

    @Bean
    public RestClient stackoverflowRestClient() {
        return RestClient.builder().baseUrl("https://api.stackexchange.com/2.3").build();
    }
}
