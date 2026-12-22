package com.api.students.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.api.students.entity.Student;
import com.api.students.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private StudentService studentService;

    @Test
    void getAllStudents_returnsListOfStudents() {
        // Arrange
        Student s1 = new Student(1, "Asha", "asha@example.com", "Pune");
        Student s2 = new Student(2, "Rohan", "rohan@example.com", "Mumbai");
        when(studentRepository.findAll()).thenReturn(List.of(s1, s2));

        // Act
        List<Student> result = studentService.getAllStudents();

        // Assert
        assertEquals(2, result.size());
        assertEquals("Asha", result.get(0).getName());
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    void saveStudent_savesAndSendsWelcomeEmail() {
        // Arrange
        Student input = new Student("Asha", "asha@example.com", "Pune");
        Student saved = new Student(1, "Asha", "asha@example.com", "Pune");
        when(studentRepository.save(input)).thenReturn(saved);

        // Act
        Student result = studentService.saveStudent(input);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(studentRepository).save(input);
        verify(emailService).sendWelcomeMessage("asha@example.com", "Asha");
    }

    @Test
    void getStudent_whenFound_returnsStudent() {
        Student s = new Student(1, "Asha", "asha@example.com", "Pune");
        when(studentRepository.findById(1)).thenReturn(Optional.of(s));

        Student result = studentService.getStudent(1);

        assertEquals("Asha", result.getName());
    }

    @Test
    void getStudent_whenMissing_throwsException() {
        when(studentRepository.findById(99)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> studentService.getStudent(99));

        assertEquals("Student not Found", ex.getMessage());
    }

    @Test
    void updateStudent_updatesFieldsAndSaves() {
        Student existing = new Student(1, "Old", "old@example.com", "Delhi");
        Student updated = new Student("New", "new@example.com", "Pune");
        when(studentRepository.findById(1)).thenReturn(Optional.of(existing));

        studentService.updateStudent(updated, 1);

        assertEquals("New", existing.getName());
        assertEquals("new@example.com", existing.getEmail());
        assertEquals("Pune", existing.getCity());
        verify(studentRepository).save(existing);
    }

    @Test
    void deleteStudent_callsDeleteById() {
        studentService.deleteStudent(1);

        verify(studentRepository, times(1)).deleteById(1);
    }
}