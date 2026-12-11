package com.douglasgd.peoplemanagement.configuration;

import com.douglasgd.peoplemanagement.department.application.CreateDepartmentService;
import com.douglasgd.peoplemanagement.department.application.port.out.DepartmentPersistencePort;
import com.douglasgd.peoplemanagement.department.domain.service.DepartmentUniquenessPolicy;
import com.douglasgd.peoplemanagement.employee.application.CreateEmployeeService;
import com.douglasgd.peoplemanagement.employee.application.DeactivateEmployeeService;
import com.douglasgd.peoplemanagement.employee.application.ListEmployeesService;
import com.douglasgd.peoplemanagement.employee.application.SearchEmployeesService;
import com.douglasgd.peoplemanagement.employee.application.port.out.DepartmentLookupPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeOutboxPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeePersistencePort;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeQueryPort;
import com.douglasgd.peoplemanagement.employee.application.port.out.PositionLookupPort;
import com.douglasgd.peoplemanagement.employee.domain.service.EmployeeRegistrationPolicy;
import com.douglasgd.peoplemanagement.position.application.CreatePositionService;
import com.douglasgd.peoplemanagement.position.application.port.out.PositionPersistencePort;
import com.douglasgd.peoplemanagement.position.domain.service.PositionUniquenessPolicy;
import com.douglasgd.peoplemanagement.shared.application.port.out.CorrelationIdProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import com.douglasgd.peoplemanagement.shared.infrastructure.transaction.SpringTransactionRunner;
import com.douglasgd.peoplemanagement.shared.infrastructure.correlation.CorrelationContext;
import com.douglasgd.peoplemanagement.messaging.infrastructure.OutboxProperties;
import java.time.Instant;
import java.util.UUID;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties(OutboxProperties.class)
public class ApplicationConfiguration {

    @Bean
    CurrentTimeProvider currentTimeProvider() {
        return Instant::now;
    }

    @Bean
    UuidGenerator uuidGenerator() {
        return UUID::randomUUID;
    }

    @Bean
    CorrelationIdProvider correlationIdProvider(CorrelationContext correlationContext) {
        return correlationContext::current;
    }

    @Bean
    TransactionRunner transactionRunner(PlatformTransactionManager transactionManager) {
        return new SpringTransactionRunner(new TransactionTemplate(transactionManager));
    }

    @Bean
    CreateDepartmentService createDepartmentService(
            DepartmentPersistencePort departmentPersistencePort,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            TransactionRunner transactionRunner) {
        return new CreateDepartmentService(
                departmentPersistencePort, new DepartmentUniquenessPolicy(), uuidGenerator, currentTimeProvider,
                transactionRunner);
    }

    @Bean
    CreatePositionService createPositionService(
            PositionPersistencePort positionPersistencePort,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            TransactionRunner transactionRunner) {
        return new CreatePositionService(
                positionPersistencePort, new PositionUniquenessPolicy(), uuidGenerator, currentTimeProvider,
                transactionRunner);
    }

    @Bean
    CreateEmployeeService createEmployeeService(
            EmployeePersistencePort employeePersistencePort,
            DepartmentLookupPort departmentLookupPort,
            PositionLookupPort positionLookupPort,
            EmployeeOutboxPort employeeOutboxPort,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            CorrelationIdProvider correlationIdProvider,
            TransactionRunner transactionRunner) {
        return new CreateEmployeeService(
                employeePersistencePort, departmentLookupPort, positionLookupPort, employeeOutboxPort,
                new EmployeeRegistrationPolicy(), uuidGenerator, currentTimeProvider, correlationIdProvider,
                transactionRunner);
    }

    @Bean
    DeactivateEmployeeService deactivateEmployeeService(
            EmployeePersistencePort employeePersistencePort,
            EmployeeOutboxPort employeeOutboxPort,
            CurrentTimeProvider currentTimeProvider,
            CorrelationIdProvider correlationIdProvider,
            TransactionRunner transactionRunner) {
        return new DeactivateEmployeeService(
                employeePersistencePort, employeeOutboxPort, currentTimeProvider, correlationIdProvider,
                transactionRunner);
    }

    @Bean
    ListEmployeesService listEmployeesService(EmployeeQueryPort employeeQueryPort) {
        return new ListEmployeesService(employeeQueryPort);
    }

    @Bean
    SearchEmployeesService searchEmployeesService(EmployeeQueryPort employeeQueryPort) {
        return new SearchEmployeesService(employeeQueryPort);
    }
}
