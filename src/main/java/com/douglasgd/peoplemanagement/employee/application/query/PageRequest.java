package com.douglasgd.peoplemanagement.employee.application.query;

/** Application pagination and ordering request. */
public record PageRequest(int page, int size, EmployeeSortField sortField, SortDirection sortDirection) {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageRequest {
        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative.");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Page size must be between 1 and 100.");
        }
        if (sortField == null || sortDirection == null) {
            throw new IllegalArgumentException("Sort field and direction must be provided.");
        }
    }

    public static PageRequest defaults() {
        return new PageRequest(DEFAULT_PAGE, DEFAULT_SIZE, EmployeeSortField.CREATED_AT, SortDirection.DESC);
    }

    /**
     * Provides the deterministic tie-breaker required for employee queries.
     *
     * @return the identifier field used as a secondary ordering criterion
     */
    public EmployeeSortField secondarySortField() {
        return EmployeeSortField.ID;
    }

    /**
     * Keeps the secondary ordering direction consistent with the requested primary ordering.
     *
     * @return the direction for the secondary identifier criterion
     */
    public SortDirection secondarySortDirection() {
        return sortDirection;
    }
}
