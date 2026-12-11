package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tools.jackson.databind.json.JsonMapper;

class OutboxSerializationContextTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class))
            .withBean(EmployeeOutboxEnvelopeSerializer.class);

    @Test
    void shouldStartOutboxSerializationWithTheProductionJacksonConfiguration() {
        contextRunner.run(context -> {
            JsonMapper jsonMapper = context.getBean(JsonMapper.class);
            EmployeeOutboxEnvelopeSerializer serializer = context.getBean(EmployeeOutboxEnvelopeSerializer.class);

            assertNotNull(jsonMapper);
            assertNotNull(serializer);
            assertInstanceOf(JsonMapper.class, jsonMapper);
        });
    }
}
