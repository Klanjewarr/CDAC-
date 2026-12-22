package com.api.students.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.api.students.entity.Student;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void saveAndFindStudentById() {
        Student student = new Student("Asha", "asha@example.com", "Pune");

        Student saved = studentRepository.save(student);
        Optional<Student> found = studentRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Asha", found.get().getName());
        assertEquals("Pune", found.get().getCity());
    }

    @Test
    void deleteStudent_removesRecord() {
        Student saved = studentRepository.save(new Student("Rohan", "rohan@example.com", "Mumbai"));

        studentRepository.deleteById(saved.getId());

        assertTrue(studentRepository.findById(saved.getId()).isEmpty());
    }
}