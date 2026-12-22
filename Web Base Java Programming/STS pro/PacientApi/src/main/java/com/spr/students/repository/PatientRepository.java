package com.spr.students.repository;

import com.spr.students.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    boolean existsByPhone(String phone);
}
