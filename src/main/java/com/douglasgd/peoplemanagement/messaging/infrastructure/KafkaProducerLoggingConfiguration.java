package com.douglasgd.peoplemanagement.messaging.infrastructure;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.LoggingProducerListener;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "people-management.messaging", name = "enabled", havingValue = "true", matchIfMissing = true)
class KafkaProducerLoggingConfiguration {

    @Bean
    LoggingProducerListener<Object, Object> kafkaProducerListener() {
        LoggingProducerListener<Object, Object> listener = new LoggingProducerListener<>();
        listener.setIncludeContents(false);
        return listener;
    }
}
