package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeePersistencePort;
import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import com.douglasgd.peoplemanagement.shared.infrastructure.persistence.PersistenceExceptionMapper;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeePersistenceAdapter implements EmployeePersistencePort {

    private final EmployeeJpaRepository repository;

    public EmployeePersistenceAdapter(EmployeeJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean isEmailAvailable(EmailAddress email) {
        return !repository.existsByEmailIgnoreCase(email.value());
    }

    @Override
    public Optional<Employee> findById(EmployeeId employeeId) {
        return repository.findById(employeeId.value()).map(EmployeeJpaEntity::toDomain);
    }

    @Override
    public void save(Employee employee) {
        try {
            repository.findById(employee.id().value())
                    .ifPresentOrElse(entity -> entity.updateFrom(employee), () -> repository.save(EmployeeJpaEntity.from(employee)));
            repository.flush();
        } catch (RuntimeException exception) {
            throw PersistenceExceptionMapper.map(exception);
        }
    }
}
