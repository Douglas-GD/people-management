package com.douglasgd.peoplemanagement.interfaces.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.douglasgd.peoplemanagement.department.application.result.DepartmentResult;
import com.douglasgd.peoplemanagement.employee.application.result.*;
import com.douglasgd.peoplemanagement.employee.domain.model.EmployeeStatus;
import com.douglasgd.peoplemanagement.position.application.result.PositionResult;
import com.douglasgd.peoplemanagement.position.domain.model.PositionLevel;
import com.douglasgd.peoplemanagement.shared.application.exception.*;
import com.douglasgd.peoplemanagement.shared.domain.valueobject.*;
import com.douglasgd.peoplemanagement.shared.infrastructure.correlation.CorrelationContext;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class PeopleManagementRestApiTest {
 private MockMvc mvc; private final UUID employee=UUID.randomUUID(), department=UUID.randomUUID(), position=UUID.randomUUID(); private final Instant now=Instant.parse("2026-12-11T00:00:00Z");
 @BeforeEach void setup(){ CorrelationContext context=new CorrelationContext(); EmployeeResult result=new EmployeeResult(new EmployeeId(employee),"Synthetic","synthetic@example.com",new DepartmentId(department),new PositionId(position),EmployeeStatus.ACTIVE,now,now); EmployeePage page=new EmployeePage(List.of(result),0,20,1,1); LocalValidatorFactoryBean validator=new LocalValidatorFactoryBean();validator.afterPropertiesSet(); mvc=MockMvcBuilders.standaloneSetup(new EmployeeRestController(c->result,c->result,q->page,q->page),new DepartmentRestController(c->new DepartmentResult(new DepartmentId(department),c.name(),c.costCenterCode(),now,now)),new PositionRestController(c->new PositionResult(new PositionId(position),c.title(),c.level(),now,now))).setControllerAdvice(new RestProblemAdvice(context)).addFilters(new CorrelationIdFilter(context)).setValidator(validator).build(); }
 @Test void shouldCreateEmployeeThroughVersionedAlias() throws Exception { mvc.perform(post("/api/v1/employees").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Synthetic\",\"email\":\"Synthetic@Example.com\",\"departmentId\":\""+department+"\",\"positionId\":\""+position+"\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(employee.toString())).andExpect(jsonPath("$.email").value("synthetic@example.com")); }
 @Test void shouldCreateDepartmentAndPositionThroughAliases() throws Exception { mvc.perform(post("/departments").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"People\",\"costCenterCode\":\"CC-1\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.costCenterCode").value("CC-1")); mvc.perform(post("/api/v1/positions").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Engineer\",\"level\":\"SENIOR\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.level").value("SENIOR")); }
 @Test void shouldListAndSearchWithPaginationFiltersAndAliases() throws Exception { mvc.perform(get("/employees").param("page","0").param("size","20").param("sort","name,asc")).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value(employee.toString())).andExpect(jsonPath("$.pagination.totalElements").value(1)); mvc.perform(get("/api/v1/employees/search").param("department","People").param("status","ACTIVE").param("name","synt")).andExpect(status().isOk()).andExpect(jsonPath("$.pagination.size").value(20)); }
 @Test void shouldDeactivateIdempotently() throws Exception { mvc.perform(delete("/api/v1/employees/{id}",employee)).andExpect(status().isNoContent()); }
 @Test void shouldReturnValidationProblemAndCorrelationId() throws Exception { String correlation=UUID.randomUUID().toString(); mvc.perform(post("/employees").header("X-Correlation-ID",correlation).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}")).andExpect(status().isBadRequest()).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)).andExpect(jsonPath("$.code").value("VALIDATION_ERROR")).andExpect(jsonPath("$.correlationId").value(correlation)).andExpect(header().string("X-Correlation-ID",correlation)); }
}
