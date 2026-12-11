package com.douglasgd.peoplemanagement;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class KafkaTestcontainersConfiguration {

    @Bean
    @ServiceConnection
    KafkaContainer kafkaContainer() {
        return new KafkaContainer(DockerImageName.parse("apache/kafka:4.2.2"));
    }

    @Bean
    NewTopic employeeEventsTopic() {
        return new NewTopic("people-management.employee.events.v1", 1, (short) 1);
    }

    @Bean
    NewTopic auditRecordsTopic() {
        return new NewTopic("people-management.audit.records.v1", 1, (short) 1);
    }

    @Bean
    NewTopic employeeEventsDltTopic() {
        return new NewTopic("people-management.employee.events.v1.dlt", 1, (short) 1);
    }

    @Bean
    NewTopic auditRecordsDltTopic() {
        return new NewTopic("people-management.audit.records.v1.dlt", 1, (short) 1);
    }
}
