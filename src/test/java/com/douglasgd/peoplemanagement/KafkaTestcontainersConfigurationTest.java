package com.douglasgd.peoplemanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import org.junit.jupiter.api.Test;

class KafkaTestcontainersConfigurationTest {

    @Test
    void shouldDeclareAllContractTopicsForTheIntegrationEnvironment() {
        KafkaTestcontainersConfiguration configuration = new KafkaTestcontainersConfiguration();

        assertEquals(Set.of(
                "people-management.employee.events.v1",
                "people-management.audit.records.v1",
                "people-management.employee.events.v1.dlt",
                "people-management.audit.records.v1.dlt"), Set.of(
                configuration.employeeEventsTopic().name(),
                configuration.auditRecordsTopic().name(),
                configuration.employeeEventsDltTopic().name(),
                configuration.auditRecordsDltTopic().name()));
    }
}
