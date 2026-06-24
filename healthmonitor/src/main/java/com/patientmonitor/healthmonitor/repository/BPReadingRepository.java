package com.patientmonitor.healthmonitor.repository;



import com.patientmonitor.healthmonitor.entity.BPReading;
import com.patientmonitor.healthmonitor.entity.Patient;
import com.patientmonitor.healthmonitor.entity.WindowType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface BPReadingRepository extends JpaRepository<BPReading, Long> {

    boolean existsByPatientAndSubmissionLocalDateAndWindowType(
            Patient patient,
            LocalDate submissionLocalDate,
            WindowType windowType
    );
}
