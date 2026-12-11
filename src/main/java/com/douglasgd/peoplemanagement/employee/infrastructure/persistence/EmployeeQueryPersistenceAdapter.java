package com.douglasgd.peoplemanagement.employee.infrastructure.persistence;

import com.douglasgd.peoplemanagement.employee.application.port.out.EmployeeQueryPort;
import com.douglasgd.peoplemanagement.employee.application.query.EmployeeSortField;
import com.douglasgd.peoplemanagement.employee.application.query.PageRequest;
import com.douglasgd.peoplemanagement.employee.application.query.SearchEmployeesQuery;
import com.douglasgd.peoplemanagement.employee.application.query.SortDirection;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeePage;
import com.douglasgd.peoplemanagement.employee.application.result.EmployeeResult;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeQueryPersistenceAdapter implements EmployeeQueryPort {

    private final EmployeeJpaRepository repository;

    public EmployeeQueryPersistenceAdapter(EmployeeJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public EmployeePage findAll(PageRequest pageRequest) {
        return toPage(repository.findAll(toPageable(pageRequest)));
    }

    @Override
    public EmployeePage search(SearchEmployeesQuery query) {
        return toPage(repository.findAll(specification(query), toPageable(query.pageRequest())));
    }

    private static Specification<EmployeeJpaEntity> specification(SearchEmployeesQuery query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (query.departmentName() != null) {
                Subquery<UUID> departmentIds = criteriaQuery.subquery(UUID.class);
                Root<DepartmentReferenceJpaEntity> department = departmentIds.from(DepartmentReferenceJpaEntity.class);
                departmentIds.select(department.get("id"));
                departmentIds.where(criteriaBuilder.equal(
                        criteriaBuilder.lower(department.get("name")), lower(query.departmentName())));
                predicates.add(root.get("departmentId").in(departmentIds));
            }
            if (query.departmentId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("departmentId"), query.departmentId().value()));
            }
            if (query.positionId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("positionId"), query.positionId().value()));
            }
            if (query.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), query.status()));
            }
            if (query.email() != null) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("email")), lower(query.email())));
            }
            if (query.name() != null) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), "%" + lower(query.name()) + "%"));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static Pageable toPageable(PageRequest pageRequest) {
        Sort.Direction primaryDirection = toDirection(pageRequest.sortDirection());
        Sort.Direction secondaryDirection = toDirection(pageRequest.secondarySortDirection());
        Sort sort = Sort.by(primaryDirection, property(pageRequest.sortField()))
                .and(Sort.by(secondaryDirection, property(pageRequest.secondarySortField())));
        return org.springframework.data.domain.PageRequest.of(pageRequest.page(), pageRequest.size(), sort);
    }

    private static EmployeePage toPage(Page<EmployeeJpaEntity> page) {
        List<EmployeeResult> content = page.getContent().stream()
                .map(EmployeeJpaEntity::toDomain)
                .map(EmployeeResult::from)
                .toList();
        return new EmployeePage(content, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    private static Sort.Direction toDirection(SortDirection direction) {
        return direction == SortDirection.ASC ? Sort.Direction.ASC : Sort.Direction.DESC;
    }

    private static String property(EmployeeSortField field) {
        return switch (field) {
            case ID -> "id";
            case NAME -> "name";
            case EMAIL -> "email";
            case STATUS -> "status";
            case CREATED_AT -> "createdAt";
            case UPDATED_AT -> "updatedAt";
        };
    }

    private static String lower(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
