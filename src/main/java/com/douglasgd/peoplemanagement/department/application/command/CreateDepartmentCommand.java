package com.douglasgd.peoplemanagement.department.application.command;

/** Application input for department creation. */
public record CreateDepartmentCommand(String name, String costCenterCode) {
}
