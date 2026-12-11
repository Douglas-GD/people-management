package com.douglasgd.peoplemanagement.employee.application;

import com.douglasgd.peoplemanagement.employee.application.port.in.ListEmployeesUseCase;
import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeQueryPort;
import com.douglasgd.peoplemanagement.employee.application.query.ListEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;

/** Executes side-effect-free employee listing. */
public final class ListEmployeesService implements ListEmployeesUseCase {

    private final EmployeeQueryPort employeeQueryPort;

    public ListEmployeesService(EmployeeQueryPort employeeQueryPort) {
        this.employeeQueryPort = employeeQueryPort;
    }

    @Override
    public EmployeePage execute(ListEmployeesQuery query) {
        return employeeQueryPort.findAll(query.pageRequest());
    }
}
