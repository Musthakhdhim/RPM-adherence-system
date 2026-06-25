package com.patientmonitor.healthmonitor.scheduler;

import com.patientmonitor.healthmonitor.entity.DailyAdherenceSummary;
import com.patientmonitor.healthmonitor.entity.Patient;
import com.patientmonitor.healthmonitor.entity.PatientStatus;
import com.patientmonitor.healthmonitor.repository.DailyAdherenceSummaryRepository;
import com.patientmonitor.healthmonitor.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdherenceScheduler {

    private final PatientRepository patientRepository;
    private final DailyAdherenceSummaryRepository summaryRepository;


//    @Scheduled(cron = "0 5 0 * * ?", zone = "UTC")
    @Scheduled(cron = "0 */1 * * * ?", zone = "UTC")

    @Transactional
    public void markMissedSubmissions() {

        LocalDate yesterday = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        log.info("Starting adherence scheduler for date: {}", yesterday);

        int page = 0;
        int size = 1000;
        Pageable pageable = PageRequest.of(page, size);

        Page<Patient> patientPage;
        do {
            patientPage = patientRepository.findAllByStatus(PatientStatus.ACTIVE, pageable);
            for (Patient patient : patientPage.getContent()) {
                processPatient(patient, yesterday);
            }
            page++;
            pageable = PageRequest.of(page, size);
        } while (patientPage.hasNext());

        log.info("Adherence scheduler completed for date: {}", yesterday);
    }

    private void processPatient(Patient patient, LocalDate date) {

        DailyAdherenceSummary summary = summaryRepository
                .findByPatientAndSummaryDate(patient, date)
                .orElse(null);

        if (summary == null) {
            DailyAdherenceSummary newSummary = new DailyAdherenceSummary();
            newSummary.setPatient(patient);
            newSummary.setSummaryDate(date);
            newSummary.setMorningSubmitted(false);
            newSummary.setEveningSubmitted(false);
            newSummary.setIsFullyAdherent(false);
            summaryRepository.save(newSummary);
            log.debug("Marked both windows missed for patient {} on {}", patient.getUuid(), date);
        } else {
            boolean bothSubmitted = summary.getMorningSubmitted() && summary.getEveningSubmitted();
            if (!bothSubmitted) {
                log.debug("Patient {} has incomplete submissions on {}", patient.getUuid(), date);
            }
        }
    }
}
