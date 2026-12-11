package com.douglasgd.peoplemanagement.department.application.port.in;

import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.department.application.result.DepartmentResult;

public interface CreateDepartmentUseCase {

    DepartmentResult execute(CreateDepartmentCommand command);
}
