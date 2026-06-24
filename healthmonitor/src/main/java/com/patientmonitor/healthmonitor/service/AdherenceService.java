package com.patientmonitor.healthmonitor.service;

import com.patientmonitor.healthmonitor.dto.AdherenceReportResponse;
import com.patientmonitor.healthmonitor.dto.ReadingRequest;
import com.patientmonitor.healthmonitor.entity.BPReading;
import com.patientmonitor.healthmonitor.entity.DailyAdherenceSummary;
import com.patientmonitor.healthmonitor.entity.Patient;
import com.patientmonitor.healthmonitor.entity.WindowType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

public interface AdherenceService {
    @Transactional
    BPReading submitReading(ReadingRequest request);
    AdherenceReportResponse getAdherenceReport(String patientUuid);
}
