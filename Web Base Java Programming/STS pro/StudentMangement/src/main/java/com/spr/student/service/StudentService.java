package com.spr.student.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.spr.student.model.Student;
import com.spr.student.repository.StudentRepository;

@Service
public class StudentService {

	private final StudentRepository studentRepository;

	public StudentService(StudentRepository studentRepository) {
		this.studentRepository = studentRepository;
	}

	public List<Student> getAllStudents() {
		return studentRepository.findAll();
	}

	public void saveStudent(Student student) {
		studentRepository.save(student);
	}

	public Student getStudent(int id) {
		return studentRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
	}

	public void updateStudent(Student student) {
		Student existing = getStudent(student.getId());
		existing.setName(student.getName());
		existing.setEmail(student.getEmail());
		existing.setCity(student.getCity());
		studentRepository.save(existing);
	}

	public void deleteStudent(int id) {
		studentRepository.deleteById(id);
	}

}
