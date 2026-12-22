package com.api.students.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.api.students.entity.Student;
import com.api.students.repository.StudentRepository;

@Service
public class StudentService {

	@Autowired
	StudentRepository studentRepository;

	@Autowired
	EmailService emailService;

	List<Student> students = null;

	public List<Student> getAllStudents() {
		students = (List<Student>) studentRepository.findAll();
		return students;
	}

	public Student saveStudent(Student student) {
		Student stud = studentRepository.save(student);
		emailService.sendWelcomeMessage(stud.getEmail(), stud.getName());
		return stud;
	}

	public Student getStudent(int id) {
		Student stud = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Student not Found"));
		return stud;
	}

	public void updateStudent(Student student, int id) {
		Student stud = getStudent(id);
		stud.setName(student.getName());
		stud.setEmail(student.getEmail());
		stud.setCity(student.getCity());

		studentRepository.save(stud);
	}

	public void deleteStudent(int id) {
		studentRepository.deleteById(id);
	}
}
