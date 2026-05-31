package backend.academy.linktracker.ai.configuration;

import backend.academy.linktracker.ai.properties.AiAgentProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfiguration {

    @Bean
    public NewTopic rawUpdatesTopic(AiAgentProperties properties) {
        return TopicBuilder.name(properties.getKafka().getInputTopic())
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic processedUpdatesTopic(AiAgentProperties properties) {
        return TopicBuilder.name(properties.getKafka().getOutputTopic())
                .partitions(1)
                .replicas(1)
                .build();
    }
}
