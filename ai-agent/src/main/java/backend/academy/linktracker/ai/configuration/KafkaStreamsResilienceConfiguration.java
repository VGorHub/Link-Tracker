package backend.academy.linktracker.ai.configuration;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.streams.errors.StreamsUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.StreamsBuilderFactoryBeanConfigurer;

@Slf4j
@Configuration
public class KafkaStreamsResilienceConfiguration {

    @Bean
    public StreamsBuilderFactoryBeanConfigurer streamsUncaughtExceptionHandlerConfigurer() {
        return factoryBean -> factoryBean.setStreamsUncaughtExceptionHandler(exception -> {
            log.atError()
                    .setMessage("Kafka Streams thread failed, replacing thread")
                    .setCause(exception)
                    .log();
            return StreamsUncaughtExceptionHandler.StreamThreadExceptionResponse.REPLACE_THREAD;
        });
    }
}
