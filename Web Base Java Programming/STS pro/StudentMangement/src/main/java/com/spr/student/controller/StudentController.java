package com.spr.student.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.spr.student.model.Student;
import com.spr.student.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/student")
public class StudentController {

	private final StudentService studentService;

	public StudentController(StudentService studentService) {
		this.studentService = studentService;
	}
	
	@RequestMapping("/")
	public String getAllStudents(Model model) {
		List<Student> students=studentService.getAllStudents();
		model.addAttribute("students",students);
		System.out.println(students);
		return "students";
	}
	
	@RequestMapping("/new")
	public String registerStudent(Model model) {
		Student student=new Student();
		model.addAttribute("student", student);
		return "studentRegister";
	}
	
	@RequestMapping(path="/save",method=RequestMethod.POST)
	public String saveStudent(@Valid @ModelAttribute Student student,BindingResult result) {
        System.out.println(student);
        if(result.hasErrors()) {
        	return "studentRegister";
        }
        studentService.saveStudent(student);
        return "redirect:/student/";
	}
	
	@RequestMapping("/edit/{id}")
	public String editStudent(@PathVariable("id") int id,Model model) {
		Student student=studentService.getStudent(id);
		model.addAttribute("student",student);
		return "studentEdit";
	}
	
	@RequestMapping(path="/update",method=RequestMethod.POST)
	public String updateStudent(@ModelAttribute Student student) {
		studentService.updateStudent(student);
		return "redirect:/student/";
	}
	
	@RequestMapping("/delete/{id}")
	public String deleteStudent(@PathVariable("id") int id) {
		studentService.deleteStudent(id);
		return "redirect:/student/";
	}
}