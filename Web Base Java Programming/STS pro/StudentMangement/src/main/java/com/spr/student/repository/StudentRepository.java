package com.spr.student.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.spr.student.model.Student;

public interface StudentRepository extends JpaRepository<Student, Integer> {

}
