package backend.academy.linktracker.ai.configuration;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class SummarizationClientConfiguration {

    @Bean
    public RestClient summarizationRestClient(AiAgentProperties properties) {
        AiAgentProperties.Summarization.Api api = properties.getSummarization().getApi();

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(api.getConnectTimeout());
        requestFactory.setReadTimeout(api.getReadTimeout());

        return RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(api.getUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + api.getToken())
                .build();
    }
}
