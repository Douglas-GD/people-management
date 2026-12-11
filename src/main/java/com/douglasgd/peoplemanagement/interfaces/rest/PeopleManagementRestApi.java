package com.douglasgd.peoplemanagement.interfaces.rest;

import com.douglasgd.peoplemanagement.department.application.command.CreateDepartmentCommand;
import com.douglasgd.peoplemanagement.department.application.port.in.CreateDepartmentUseCase;
import com.douglasgd.peoplemanagement.department.application.result.DepartmentResult;
import com.douglasgd.peoplemanagement.employee.application.command.CreateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.command.DeactivateEmployeeCommand;
import com.douglasgd.peoplemanagement.employee.application.port.in.*;
import com.douglasgd.peoplemanagement.employee.application.query.*;
import com.douglasgd.peoplemanagement.employee.application.result.*;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.position.application.command.CreatePositionCommand;
import com.douglasgd.peoplemanagement.position.application.port.in.CreatePositionUseCase;
import com.douglasgd.peoplemanagement.position.application.result.PositionResult;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.shared.application.exception.*;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.*;
import com.douglasgd.peoplemanagement.shared.infrastructure.correlation.CorrelationContext;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.time.Instant;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/employees", "/api/v1/employees"})
class EmployeeRestController {
    private final CreateEmployeeUseCase create; private final DeactivateEmployeeUseCase deactivate;
    private final ListEmployeesUseCase list; private final SearchEmployeesUseCase search;
    EmployeeRestController(CreateEmployeeUseCase create, DeactivateEmployeeUseCase deactivate, ListEmployeesUseCase list, SearchEmployeesUseCase search) { this.create=create; this.deactivate=deactivate; this.list=list; this.search=search; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Create an employee") EmployeeDto create(@Valid @RequestBody CreateEmployeeRequest r) { return EmployeeDto.of(create.execute(new CreateEmployeeCommand(r.name(),r.email(),new DepartmentId(r.departmentId()),new PositionId(r.positionId())))); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deactivate(@PathVariable UUID id) { deactivate.execute(new DeactivateEmployeeCommand(new EmployeeId(id))); }
    @GetMapping @Operation(summary="List employees") EmployeePageDto list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="createdAt,desc") String sort) { return EmployeePageDto.of(list.execute(new ListEmployeesQuery(page(page,size,sort)))); }
    @GetMapping("/search") @Operation(summary="Search employees") EmployeePageDto search(@RequestParam(required=false) String department,@RequestParam(required=false) UUID departmentId,@RequestParam(required=false) UUID positionId,@RequestParam(required=false) EmployeeStatus status,@RequestParam(required=false) String email,@RequestParam(required=false) String name,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="createdAt,desc") String sort) { return EmployeePageDto.of(search.execute(new SearchEmployeesQuery(department,departmentId==null?null:new DepartmentId(departmentId),positionId==null?null:new PositionId(positionId),status,email,name,page(page,size,sort)))); }
    private PageRequest page(int page,int size,String value) { String[] parts=value.split(",",-1); if(parts.length!=2) throw new IllegalArgumentException("Sort must use field,direction."); return new PageRequest(page,size,EmployeeSortField.valueOf(parts[0].replaceAll("([a-z])([A-Z])","$1_$2").toUpperCase(Locale.ROOT)),SortDirection.valueOf(parts[1].toUpperCase(Locale.ROOT))); }
}
@RestController @RequestMapping({"/departments", "/api/v1/departments"}) class DepartmentRestController { private final CreateDepartmentUseCase create; DepartmentRestController(CreateDepartmentUseCase create){this.create=create;} @PostMapping @ResponseStatus(HttpStatus.CREATED) DepartmentDto create(@Valid @RequestBody CreateDepartmentRequest r){return DepartmentDto.of(create.execute(new CreateDepartmentCommand(r.name(),r.costCenterCode())));} }
@RestController @RequestMapping({"/positions", "/api/v1/positions"}) class PositionRestController { private final CreatePositionUseCase create; PositionRestController(CreatePositionUseCase create){this.create=create;} @PostMapping @ResponseStatus(HttpStatus.CREATED) PositionDto create(@Valid @RequestBody CreatePositionRequest r){return PositionDto.of(create.execute(new CreatePositionCommand(r.title(),r.level())));} }

record CreateEmployeeRequest(@NotBlank @Size(max=150) String name,@NotBlank @Email @Size(max=254) String email,@NotNull UUID departmentId,@NotNull UUID positionId){}
record CreateDepartmentRequest(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=50) String costCenterCode){}
record CreatePositionRequest(@NotBlank @Size(max=100) String title,@NotNull PositionLevel level){}
record EmployeeDto(UUID id,String name,String email,UUID departmentId,UUID positionId,EmployeeStatus status,Instant createdAt,Instant updatedAt){static EmployeeDto of(EmployeeResult r){return new EmployeeDto(r.id().value(),r.name(),r.email(),r.departmentId().value(),r.positionId().value(),r.status(),r.createdAt(),r.updatedAt());}}
record DepartmentDto(UUID id,String name,String costCenterCode,Instant createdAt,Instant updatedAt){static DepartmentDto of(DepartmentResult r){return new DepartmentDto(r.id().value(),r.name(),r.costCenterCode(),r.createdAt(),r.updatedAt());}}
record PositionDto(UUID id,String title,PositionLevel level,Instant createdAt,Instant updatedAt){static PositionDto of(PositionResult r){return new PositionDto(r.id().value(),r.title(),r.level(),r.createdAt(),r.updatedAt());}}
record EmployeePageDto(List<EmployeeDto> content,PaginationDto pagination){static EmployeePageDto of(EmployeePage p){return new EmployeePageDto(p.content().stream().map(EmployeeDto::of).toList(),new PaginationDto(p.page(),p.size(),p.totalElements(),p.totalPages()));}}
record PaginationDto(int page,int size,long totalElements,int totalPages){}

@RestControllerAdvice class RestProblemAdvice {
 private final CorrelationContext correlationContext; RestProblemAdvice(CorrelationContext correlationContext){this.correlationContext=correlationContext;}
 @ExceptionHandler(ResourceNotFoundException.class) ProblemDetail notFound(ResourceNotFoundException e,HttpServletRequest r){return problem(404,"EMPLOYEE_NOT_FOUND",e.getMessage(),r);}
 @ExceptionHandler(InvalidReferenceException.class) ProblemDetail invalid(InvalidReferenceException e,HttpServletRequest r){return problem(422,e.getMessage().contains("position")?"POSITION_NOT_FOUND":"DEPARTMENT_NOT_FOUND",e.getMessage(),r);}
 @ExceptionHandler(BusinessConflictException.class) ProblemDetail conflict(BusinessConflictException e,HttpServletRequest r){return problem(409,"CONFLICT",e.getMessage(),r);}
 @ExceptionHandler({IllegalArgumentException.class,org.springframework.web.bind.MethodArgumentNotValidException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class}) ProblemDetail validation(Exception e,HttpServletRequest r){return problem(400,"VALIDATION_ERROR","One or more fields are invalid.",r);}
 private ProblemDetail problem(int status,String code,String detail,HttpServletRequest r){ProblemDetail p=ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status),detail);p.setType(URI.create("urn:people-management:problem:"+code.toLowerCase(Locale.ROOT).replace('_','-')));p.setTitle(status==400?"Validation error":HttpStatus.valueOf(status).getReasonPhrase());p.setProperty("code",code);p.setProperty("correlationId",correlationContext.current().toString());return p;}
}
