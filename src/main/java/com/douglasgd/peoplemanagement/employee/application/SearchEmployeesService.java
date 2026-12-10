package com.douglasgd.peoplemanagement.employee.application;

import com.douglasgd.peoplemanagement.employee.application.port.in.SearchEmployeesUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeQueryPort;
import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;

/** Executes side-effect-free employee search. */
public final class SearchEmployeesService implements SearchEmployeesUseCase {

    private final EmployeeQueryPort employeeQueryPort;

    public SearchEmployeesService(EmployeeQueryPort employeeQueryPort) {
        this.employeeQueryPort = employeeQueryPort;
    }

    @Override
    public EmployeePage execute(SearchEmployeesQuery query) {
        return employeeQueryPort.search(query);
    }
}
