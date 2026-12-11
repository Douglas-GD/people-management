package com.douglasgd.peoplemanagement.shared.infrastructure.persistence;

import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.exception.InvalidReferenceException;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** Converts only expected database conflicts without hiding serialization or other internal failures. */
public final class PersistenceExceptionMapper {

    private PersistenceExceptionMapper() {
    }

    public static RuntimeException map(RuntimeException exception) {
        if (exception instanceof ObjectOptimisticLockingFailureException) {
            return new BusinessConflictException("The record was changed concurrently.");
        }
        if (!(exception instanceof DataIntegrityViolationException)) {
            return exception;
        }
        String constraintName = constraintName(exception);
        if ("fk_employees_department".equals(constraintName) || "fk_employees_position".equals(constraintName)) {
            return new InvalidReferenceException("The referenced resource does not exist.");
        }
        return new BusinessConflictException("The operation conflicts with persisted data.");
    }

    private static String constraintName(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof ConstraintViolationException constraintViolationException) {
                return constraintViolationException.getConstraintName();
            }
            current = current.getCause();
        }
        return null;
    }
}
