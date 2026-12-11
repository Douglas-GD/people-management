package com.douglasgd.peoplemanagement.employee.application.port.out;

import com.douglasgd.peoplemanagement.employee.application.query.PageRequest;
import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;

public interface EmployeeQueryPort {

    /**
     * Lists employees applying the primary sort and the identifier tie-breaker from the request.
     */
    EmployeePage findAll(PageRequest pageRequest);

    /**
     * Searches employees combining non-null filters with AND and applying the request ordering.
     */
    EmployeePage search(SearchEmployeesQuery query);
}
