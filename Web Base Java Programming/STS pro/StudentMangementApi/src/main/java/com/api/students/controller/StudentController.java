package com.api.students.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.students.entity.Student;
import com.api.students.service.StudentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/students")
@Tag(name = "Student Management System API", description = "This app manages student data")
public class StudentController {

	@Autowired
	StudentService studentService;

	@GetMapping("/")
	@Operation(summary = "Show Records Of All Students", description = "Fetches information of all students")
	@ApiResponses({
		@ApiResponse(responseCode = "404", description = "Not Available"),
		@ApiResponse(responseCode = "302", description = "Data Fetched Successfully")
	})
	public ResponseEntity<List<Student>> getStudents() {
		List<Student> students = studentService.getAllStudents();
		if (students.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}
		return ResponseEntity.status(HttpStatus.FOUND).body(students);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Show Record Of Single Student", description = "Fetches information of a single student")
	@ApiResponses({
		@ApiResponse(responseCode = "500", description = "Server Error"),
		@ApiResponse(responseCode = "302", description = "Data Fetched Successfully")
	})
	public ResponseEntity<Student> getStudent(@PathVariable("id") int id) {
		try {
			Student student = studentService.getStudent(id);
			return ResponseEntity.status(HttpStatus.FOUND).body(student);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@PostMapping("/")
	@Operation(summary = "Add Student", description = "Adds a student to the database and sends a welcome email")
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Data added successfully"),
		@ApiResponse(responseCode = "406", description = "Data not added")
	})
	public ResponseEntity<Student> addStudent(@RequestBody Student student) {
		try {
			Student stud = studentService.saveStudent(student);
			return ResponseEntity.status(HttpStatus.CREATED).body(stud);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
		}
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update Student", description = "Updates student data using id")
	@ApiResponses({
		@ApiResponse(responseCode = "304", description = "Failed to update"),
		@ApiResponse(responseCode = "200", description = "Data Updated Successfully")
	})
	public ResponseEntity<Void> updateStudent(@RequestBody Student student, @PathVariable("id") int id) {
		try {
			studentService.updateStudent(student, id);
			return ResponseEntity.status(HttpStatus.OK).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_MODIFIED).build();
		}
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a Student", description = "Deletes a student from the database")
	@ApiResponses({
		@ApiResponse(responseCode = "406", description = "Failed to delete"),
		@ApiResponse(responseCode = "202", description = "Data deleted Successfully")
	})
	public ResponseEntity<Void> deleteStudent(@PathVariable("id") int id) {
		try {
			studentService.deleteStudent(id);
			return ResponseEntity.status(HttpStatus.ACCEPTED).build();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).build();
		}
	}

	//**************************************************************************

	/*@GetMapping("/")
	public List<Student> getStudents() {
		List<Student> students = studentService.getAllStudents();
		return students;
	}

	@GetMapping("/{id}")
	public Student getStudent(@PathVariable("id") int id) {
		Student student = studentService.getStudent(id);
		return student;
	}

	@PostMapping("/")
	public Student addStudent(@RequestBody Student student) {
		Student stud = studentService.saveStudent(student);
		return stud;
	}

	@PutMapping("/{id}")
	public void updateStudent(@RequestBody Student student, @PathVariable("id") int id) {
		studentService.updateStudent(student, id);
	}

	@DeleteMapping("/{id}")
	public void deleteStudent(@PathVariable("id") int id) {
		studentService.deleteStudent(id);
	}*/

}
