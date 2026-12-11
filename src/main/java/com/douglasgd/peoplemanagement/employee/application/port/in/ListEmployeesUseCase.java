package com.douglasgd.peoplemanagement.employee.application.port.in;

import com.douglasgd.peoplemanagement.employee.application.query.ListEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;

public interface ListEmployeesUseCase {

    EmployeePage execute(ListEmployeesQuery query);
}
