package com.douglasgd.peoplemanagement.interfaces.rest;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OpenApiConfiguration {
    @Bean OpenAPI peopleManagementOpenApi() { return new OpenAPI().info(new Info().title("People Management API").version("v1").description("Employee, department and position management API.")); }
}
