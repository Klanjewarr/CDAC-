package com.spr.students.service;

import com.spr.students.dto.PatientRequest;
import com.spr.students.dto.PatientResponse;
import com.spr.students.entity.Patient;
import com.spr.students.exception.DuplicateResourceException;
import com.spr.students.exception.ResourceNotFoundException;
import com.spr.students.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientResponse create(PatientRequest request) {
        if (patientRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone number already registered: " + request.phone());
        }
        Patient patient = new Patient();
        applyRequest(patient, request);
        Patient saved = patientRepository.save(patient);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<PatientResponse> getAll(Pageable pageable) {
        return patientRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public PatientResponse getById(Long id) {
        Patient patient = findOrThrow(id);
        return toResponse(patient);
    }

    public PatientResponse update(Long id, PatientRequest request) {
        Patient patient = findOrThrow(id);
        boolean phoneChanged = !patient.getPhone().equals(request.phone());
        if (phoneChanged && patientRepository.existsByPhone(request.phone())) {
            throw new DuplicateResourceException("Phone number already registered: " + request.phone());
        }
        applyRequest(patient, request);
        return toResponse(patientRepository.save(patient));
    }

    public void delete(Long id) {
        Patient patient = findOrThrow(id);
        patientRepository.delete(patient);
    }

    private Patient findOrThrow(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
    }

    private void applyRequest(Patient target, PatientRequest req) {
        target.setFirstName(req.firstName());
        target.setLastName(req.lastName());
        target.setDateOfBirth(req.dateOfBirth());
        target.setGender(req.gender());
        target.setPhone(req.phone());
        target.setEmail(req.email());
        target.setAddress(req.address());
        target.setBloodGroup(req.bloodGroup());
    }

    private PatientResponse toResponse(Patient p) {
        return new PatientResponse(
                p.getId(),
                p.getFirstName(),
                p.getLastName(),
                p.getDateOfBirth(),
                p.getGender(),
                p.getPhone(),
                p.getEmail(),
                p.getAddress(),
                p.getBloodGroup(),
                p.getRegisteredAt()
        );
    }
}
