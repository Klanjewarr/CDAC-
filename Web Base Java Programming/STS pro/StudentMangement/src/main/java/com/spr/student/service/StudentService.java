package com.spr.student.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.spr.student.model.Student;

@Service
public class StudentService {
	
	List<Student> students;
	
	public StudentService() {
		students=new ArrayList<>();
		students.add(new Student(101, "Ramesh", "ram@gmail.com", "Rampur"));
		students.add(new Student(102, "Suresh", "sur@gmail.com", "Surat"));
		students.add(new Student(103, "Mahesh", "mah@gmail.com", "Mumbai"));
	}
	
	public List<Student> getAllStudents(){
		return students;
	}
	
	public void saveStudent(Student student) {
		students.add(student);
		System.out.println(students);
	}
	
	public Student getStudent(int id) {
		Student stud=null;
		stud=students.stream().filter(s->s.getId()==id).findFirst().get();
		return stud;
	}
	
	public void updateStudent(Student student) {
		students=students.stream().map(s->{
			if(s.getId()==student.getId()) {
				s.setName(student.getName());
				s.setEmail(student.getEmail());
				s.setCity(student.getCity());
			}
			return s;
			
		}).collect(Collectors.toList());
	}
	
	public void deleteStudent(int id) {
		students=students.stream().filter(s->s.getId()!=id).collect(Collectors.toList());
	}

}
