package com.douglasgd.peoplemanagement.employee.application.result;

import java.util.List;

/** Paginated employee query result independent of framework pagination types. */
public record EmployeePage(List<EmployeeResult> content, int page, int size, long totalElements, int totalPages) {

    public EmployeePage {
        content = List.copyOf(content);
        if (page < 0 || size < 1 || totalElements < 0 || totalPages < 0) {
            throw new IllegalArgumentException("Page result values must not be negative.");
        }
    }
}
