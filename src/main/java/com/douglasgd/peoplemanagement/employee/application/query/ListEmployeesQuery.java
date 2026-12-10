package com.douglasgd.peoplemanagement.employee.application.query;

/** Application input for employee listing. */
public record ListEmployeesQuery(PageRequest pageRequest) {

    public ListEmployeesQuery {
        if (pageRequest == null) {
            pageRequest = PageRequest.defaults();
        }
    }
}
