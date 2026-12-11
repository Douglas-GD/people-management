package com.douglasgd.peoplemanagement.employee.application.port.in;

import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;

public interface CreateEmployeeUseCase {

    EmployeeResult execute(CreateEmployeeCommand command);
}
