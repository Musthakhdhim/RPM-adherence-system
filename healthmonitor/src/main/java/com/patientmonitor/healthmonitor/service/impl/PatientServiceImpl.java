package com.patientmonitor.healthmonitor.service.impl;


import com.patientmonitor.healthmonitor.dto.PatientRequest;
import com.patientmonitor.healthmonitor.dto.PatientResponse;
import com.patientmonitor.healthmonitor.entity.Patient;
import com.patientmonitor.healthmonitor.entity.PatientStatus;
import com.patientmonitor.healthmonitor.exception.PatientAlreadyExistsException;
import com.patientmonitor.healthmonitor.exception.PatientNotFoundException;
import com.patientmonitor.healthmonitor.repository.PatientRepository;
import com.patientmonitor.healthmonitor.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public PatientResponse createPatient(PatientRequest request) {

        boolean exists = patientRepository.findByUuid(request.getUuid()).isPresent();
        if (exists) {
            throw new PatientAlreadyExistsException("Patient already exists with UUID: " + request.getUuid());
        }

        Patient patient = new Patient();
        patient.setUuid(request.getUuid());
        patient.setTimezoneOffset(request.getTimezoneOffset());
        patient.setEnrollmentDate(request.getEnrollmentDate());

        if (request.getStatus() != null) {
            patient.setStatus(request.getStatus());
        } else {
            patient.setStatus(PatientStatus.ACTIVE);
        }

        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient created successfully with UUID: {}", savedPatient.getUuid());

        return mapToResponse(savedPatient);
    }

    @Override
    public PatientResponse getPatientByUuid(String uuid) {
        Patient patient = patientRepository.findByUuid(uuid)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with UUID: " + uuid));
        return mapToResponse(patient);
    }

    private PatientResponse mapToResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .uuid(patient.getUuid())
                .timezoneOffset(patient.getTimezoneOffset())
                .status(patient.getStatus())
                .enrollmentDate(patient.getEnrollmentDate())
                .build();
    }
}
