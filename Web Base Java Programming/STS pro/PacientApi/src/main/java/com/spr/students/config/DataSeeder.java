package com.spr.students.config;

import com.spr.students.entity.Patient;
import com.spr.students.repository.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final PatientRepository patientRepository;

    @Override
    public void run(String... args) {
        if (patientRepository.count() > 0) {
            return;
        }

        List<Patient> seedPatients = List.of(
                build("Aarav", "Sharma", LocalDate.of(1995, 4, 12), "Male", "9876543210",
                        "aarav.sharma@example.com", "12 MG Road, Pune", "O+"),
                build("Diya", "Patel", LocalDate.of(1998, 9, 25), "Female", "9823456781",
                        "diya.patel@example.com", "45 SG Highway, Ahmedabad", "A+"),
                build("Rohan", "Deshmukh", LocalDate.of(1990, 1, 8), "Male", "9765432102",
                        "rohan.deshmukh@example.com", "8 FC Road, Pune", "B+"),
                build("Ananya", "Iyer", LocalDate.of(2001, 6, 17), "Female", "9845012343",
                        "ananya.iyer@example.com", "23 Indiranagar, Bengaluru", "AB+"),
                build("Vikram", "Nair", LocalDate.of(1985, 11, 30), "Male", "9890123454",
                        "vikram.nair@example.com", "19 Marine Drive, Kochi", "O-"),
                build("Sneha", "Kulkarni", LocalDate.of(1993, 3, 5), "Female", "9811223345",
                        "sneha.kulkarni@example.com", "77 Baner Road, Pune", "A-"),
                build("Kabir", "Verma", LocalDate.of(1988, 7, 22), "Male", "9900112236",
                        "kabir.verma@example.com", "104 Connaught Place, Delhi", "B-"),
                build("Meera", "Joshi", LocalDate.of(1996, 12, 14), "Female", "9867012347",
                        "meera.joshi@example.com", "31 Bandra West, Mumbai", "AB-")
        );

        patientRepository.saveAll(seedPatients);
        log.info("Seeded {} sample patients into H2 database", seedPatients.size());
    }

    private Patient build(
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            String gender,
            String phone,
            String email,
            String address,
            String bloodGroup) {
        Patient patient = new Patient();
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDateOfBirth(dateOfBirth);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        patient.setBloodGroup(bloodGroup);
        return patient;
    }
}
