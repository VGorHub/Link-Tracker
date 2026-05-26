package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.properties.NotificationKafkaConsumerProperties;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfiguration {

    @Bean
    public DefaultErrorHandler kafkaListenerErrorHandler(
            KafkaOperations<Object, Object> kafkaOperations, NotificationKafkaConsumerProperties properties) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaOperations,
                (consumerRecord, exception) -> new TopicPartition(
                        consumerRecord.topic() + properties.getDltSuffix(), consumerRecord.partition()));
        recoverer.setLogRecoveryRecord(true);

        return new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(properties.getRetryInterval().toMillis(), properties.getMaxRetryAttempts()));
    }
}
