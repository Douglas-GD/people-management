package com.douglasgd.peoplemanagement.department.application;

import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.department.application.port.in.CreateDepartmentUseCase;
import com.douglasgd.peoplemanagement.department.application.port.out.DepartmentPersistencePort;
import com.douglasgd.peoplemanagement.department.application.result.DepartmentResult;
import com.douglasgd.peoplemanagement.department.domain.model.Department;
import com.douglasgd.peoplemanagement.department.domain.service.DepartmentUniquenessPolicy;
import com.douglasgd.peoplemanagement.department.domain.valueobject.CostCenterCode;
import com.douglasgd.peoplemanagement.department.domain.valueobject.DepartmentName;
import com.douglasgd.peoplemanagement.shared.application.exception.BusinessConflictException;
import com.douglasgd.peoplemanagement.shared.application.port.out.CurrentTimeProvider;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import com.douglasgd.peoplemanagement.shared.application.port.out.UuidGenerator;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.DepartmentId;

/** Coordinates department creation without depending on persistence technology. */
public final class CreateDepartmentService implements CreateDepartmentUseCase {

    private final DepartmentPersistencePort departmentPersistencePort;
    private final DepartmentUniquenessPolicy uniquenessPolicy;
    private final UuidGenerator uuidGenerator;
    private final CurrentTimeProvider currentTimeProvider;
    private final TransactionRunner transactionRunner;

    public CreateDepartmentService(
            DepartmentPersistencePort departmentPersistencePort,
            DepartmentUniquenessPolicy uniquenessPolicy,
            UuidGenerator uuidGenerator,
            CurrentTimeProvider currentTimeProvider,
            TransactionRunner transactionRunner) {
        this.departmentPersistencePort = departmentPersistencePort;
        this.uniquenessPolicy = uniquenessPolicy;
        this.uuidGenerator = uuidGenerator;
        this.currentTimeProvider = currentTimeProvider;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public DepartmentResult execute(CreateDepartmentCommand command) {
        return transactionRunner.execute(() -> {
            DepartmentName name = new DepartmentName(command.name());
            CostCenterCode costCenterCode = new CostCenterCode(command.costCenterCode());
            boolean nameAvailable = departmentPersistencePort.isNameAvailable(name);
            boolean costCenterCodeAvailable = departmentPersistencePort.isCostCenterCodeAvailable(costCenterCode);
            validateAvailability(nameAvailable, costCenterCodeAvailable);

            Department department = Department.create(
                    new DepartmentId(uuidGenerator.next()), name, costCenterCode, currentTimeProvider.now());
            departmentPersistencePort.save(department);
            return DepartmentResult.from(department);
        });
    }

    private void validateAvailability(boolean nameAvailable, boolean costCenterCodeAvailable) {
        try {
            uniquenessPolicy.validate(nameAvailable, costCenterCodeAvailable);
        } catch (IllegalStateException exception) {
            throw new BusinessConflictException(exception.getMessage());
        }
    }
}
