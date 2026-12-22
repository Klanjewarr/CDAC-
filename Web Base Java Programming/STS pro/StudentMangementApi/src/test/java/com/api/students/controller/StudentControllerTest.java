package com.api.students.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.api.students.entity.Student;
import com.api.students.service.StudentService;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void getStudents_returns302AndJsonList() throws Exception {
        Student s = new Student(1, "Asha", "asha@example.com", "Pune");
        when(studentService.getAllStudents()).thenReturn(List.of(s));

        mockMvc.perform(get("/students/"))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$[0].name").value("Asha"))
                .andExpect(jsonPath("$[0].city").value("Pune"));
    }

    @Test
    void getStudents_whenEmpty_returns404() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of());

        mockMvc.perform(get("/students/"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addStudent_returns201AndCreatedStudent() throws Exception {
        Student saved = new Student(1, "Asha", "asha@example.com", "Pune");
        when(studentService.saveStudent(any(Student.class))).thenReturn(saved);

        String body = """
                {
                  "name": "Asha",
                  "email": "asha@example.com",
                  "city": "Pune"
                }
                """;

        mockMvc.perform(post("/students/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Asha"));
    }

    @Test
    void deleteStudent_returns202() throws Exception {
        doNothing().when(studentService).deleteStudent(1);

        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isAccepted());
    }
}