package com.spr.student.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.spr.student.model.Student;
import com.spr.student.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

	@Mock
	private StudentRepository studentRepository;

	@InjectMocks
	private StudentService studentService;

	@Test
	void getAllStudents_returnsAllFromRepository() {
		List<Student> expected = List.of(
				new Student(1, "Ramesh", "ram@gmail.com", "Rampur"),
				new Student(2, "Suresh", "sur@gmail.com", "Surat"));
		when(studentRepository.findAll()).thenReturn(expected);

		List<Student> result = studentService.getAllStudents();

		assertEquals(2, result.size());
		verify(studentRepository).findAll();
	}

	@Test
	void getStudent_existingId_returnsStudent() {
		Student expected = new Student(101, "Ramesh", "ram@gmail.com", "Rampur");
		when(studentRepository.findById(101)).thenReturn(Optional.of(expected));

		Student student = studentService.getStudent(101);

		assertEquals("Ramesh", student.getName());
		assertEquals("Rampur", student.getCity());
	}

	@Test
	void getStudent_missingId_throwsIllegalArgumentException() {
		when(studentRepository.findById(999)).thenReturn(Optional.empty());

		IllegalArgumentException ex = assertThrows(
				IllegalArgumentException.class,
				() -> studentService.getStudent(999));

		assertTrue(ex.getMessage().contains("999"));
	}

	@Test
	void updateStudent_updatesFieldsAndSaves() {
		Student existing = new Student(1, "Ramesh", "ram@gmail.com", "Rampur");
		Student updated = new Student(1, "Ramesh K", "ramesh.k@gmail.com", "Pune");
		when(studentRepository.findById(1)).thenReturn(Optional.of(existing));

		studentService.updateStudent(updated);

		assertEquals("Ramesh K", existing.getName());
		assertEquals("ramesh.k@gmail.com", existing.getEmail());
		assertEquals("Pune", existing.getCity());
		verify(studentRepository).save(existing);
	}

	@Test
	void deleteStudent_delegatesToRepository() {
		studentService.deleteStudent(1);

		verify(studentRepository).deleteById(1);
	}

}
