package com.douglasgd.peoplemanagement.employee.application.port.in;

import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;

public interface SearchEmployeesUseCase {

    EmployeePage execute(SearchEmployeesQuery query);
}
