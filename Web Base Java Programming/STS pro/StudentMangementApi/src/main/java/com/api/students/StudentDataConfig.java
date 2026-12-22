package com.api.students;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(
		title = "Student Management System",
		version = "1.0",
		description = "Manages Student Records"))
public class StudentDataConfig {

}
