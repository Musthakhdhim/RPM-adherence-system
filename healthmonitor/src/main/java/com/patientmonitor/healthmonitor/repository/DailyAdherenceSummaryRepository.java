package com.patientmonitor.healthmonitor.repository;

import com.patientmonitor.healthmonitor.entity.DailyAdherenceSummary;
import com.patientmonitor.healthmonitor.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyAdherenceSummaryRepository extends JpaRepository<DailyAdherenceSummary, Long> {

    Optional<DailyAdherenceSummary> findByPatientAndSummaryDate(Patient patient, LocalDate summaryDate);

    List<DailyAdherenceSummary> findAllByPatientAndSummaryDateBetween(
            Patient patient,
            LocalDate startDate,
            LocalDate endDate
    );

    @Modifying
    @Transactional
    @Query("UPDATE DailyAdherenceSummary d SET d.morningSubmitted = true WHERE d.patient = :patient AND d.summaryDate = :date")
    void markMorningSubmitted(@Param("patient") Patient patient, @Param("date") LocalDate date);

    @Modifying
    @Transactional
    @Query("UPDATE DailyAdherenceSummary d SET d.eveningSubmitted = true WHERE d.patient = :patient AND d.summaryDate = :date")
    void markEveningSubmitted(@Param("patient") Patient patient, @Param("date") LocalDate date);

    @Modifying
    @Transactional
    @Query("UPDATE DailyAdherenceSummary d SET d.isFullyAdherent = true WHERE d.patient = :patient AND d.summaryDate = :date")
    void markFullyAdherent(@Param("patient") Patient patient, @Param("date") LocalDate date);
}