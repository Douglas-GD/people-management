package com.douglasgd.peoplemanagement.messaging.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.douglasgd.peoplemanagement.KafkaTestcontainersConfiguration;
import com.douglasgd.peoplemanagement.TestcontainersConfiguration;
import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.department.application.port.in.CreateDepartmentUseCase;
import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.port.in.CreateEmployeeUseCase;
import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.port.in.CreatePositionUseCase;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import java.time.Duration;
import java.util.UUID;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@Import({TestcontainersConfiguration.class, KafkaTestcontainersConfiguration.class})
@SpringBootTest(properties = "people-management.messaging.enabled=true")
class MessagingAuditIntegrationTest {

    @Autowired private CreateDepartmentUseCase createDepartmentUseCase;
    @Autowired private CreatePositionUseCase createPositionUseCase;
    @Autowired private CreateEmployeeUseCase createEmployeeUseCase;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    void shouldPublishEmployeeEventAndPersistItsImmutableAuditHistory() {
        String suffix = UUID.randomUUID().toString();
        var department = createDepartmentUseCase.execute(new CreateDepartmentCommand("People " + suffix, "CC-" + suffix));
        var position = createPositionUseCase.execute(new CreatePositionCommand("Engineer " + suffix, PositionLevel.SENIOR));
        createEmployeeUseCase.execute(new CreateEmployeeCommand("Synthetic", "employee-" + suffix + "@example.com",
                department.id(), position.id()));

        Awaitility.await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> {
            assertEquals(1L, count("employee_events"));
            assertEquals(1L, count("employees_log"));
            assertEquals(1L, count("employee_events_log"));
        });
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
