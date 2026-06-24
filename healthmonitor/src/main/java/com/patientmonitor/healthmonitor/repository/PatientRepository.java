package com.patientmonitor.healthmonitor.repository;


import com.patientmonitor.healthmonitor.entity.Patient;
import com.patientmonitor.healthmonitor.entity.PatientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByUuid(String uuid);

    Page<Patient> findAllByStatus(PatientStatus status, Pageable pageable);
}