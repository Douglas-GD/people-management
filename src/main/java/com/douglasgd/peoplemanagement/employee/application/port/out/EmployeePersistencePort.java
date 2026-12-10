package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.employee.domain.model.Employee;
import com.douglasgd.peoplemanagement.employee.domain.valueobject.EmailAddress;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.EmployeeId;
import java.util.Optional;

public interface EmployeePersistencePort {

    boolean isEmailAvailable(EmailAddress email);

    Optional<Employee> findById(EmployeeId employeeId);

    void save(Employee employee);
}
