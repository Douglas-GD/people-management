package com.douglasgd.peoplemanagement.employee.application.port.in;

import com.douglasgd.peoplemanagement.employee.application.command.DeactivateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;

public interface DeactivateEmployeeUseCase {

    EmployeeResult execute(DeactivateEmployeeCommand command);
}
