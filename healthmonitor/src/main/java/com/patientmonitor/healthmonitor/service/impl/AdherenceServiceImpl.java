package com.patientmonitor.healthmonitor.service.impl;

import com.patientmonitor.healthmonitor.dto.AdherenceReportResponse;
import com.patientmonitor.healthmonitor.dto.ReadingRequest;
import com.patientmonitor.healthmonitor.dto.ReadingResponse;
import com.patientmonitor.healthmonitor.entity.*;
import com.patientmonitor.healthmonitor.exception.DuplicateReadingException;
import com.patientmonitor.healthmonitor.exception.InvalidSubmissionWindowException;
import com.patientmonitor.healthmonitor.exception.PatientNotActiveException;
import com.patientmonitor.healthmonitor.exception.PatientNotFoundException;
import com.patientmonitor.healthmonitor.repository.BPReadingRepository;
import com.patientmonitor.healthmonitor.repository.DailyAdherenceSummaryRepository;
import com.patientmonitor.healthmonitor.repository.PatientRepository;
import com.patientmonitor.healthmonitor.service.AdherenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdherenceServiceImpl implements AdherenceService {

    private final PatientRepository patientRepository;
    private final BPReadingRepository bpReadingRepository;
    private final DailyAdherenceSummaryRepository summaryRepository;
    private final ModelMapper modelMapper;

    private static final int MORNING_START = 6;
    private static final int MORNING_END = 12;
    private static final int EVENING_START = 18;
    private static final int EVENING_END = 22;

    @Transactional
    public ReadingResponse submitReading(ReadingRequest request) {

        Patient patient = patientRepository.findByUuid(request.getPatientUuid())
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with UUID: " + request.getPatientUuid()));

        if (patient.getStatus() != PatientStatus.ACTIVE) {
            throw new PatientNotActiveException(
                    "Patient is not ACTIVE. Current status: " + patient.getStatus()
            );
        }

        OffsetDateTime incomingTimestamp = request.getReadingTimestamp();

        OffsetDateTime utcTimestamp = incomingTimestamp.withOffsetSameInstant(ZoneOffset.UTC);

        String timezoneOffset = patient.getTimezoneOffset();
        ZoneOffset zoneOffset = ZoneOffset.of(timezoneOffset);
        LocalDateTime patientLocalTime = utcTimestamp.atZoneSameInstant(ZoneOffset.UTC)
                .withZoneSameInstant(zoneOffset)
                .toLocalDateTime();

        int hour = patientLocalTime.getHour();
        WindowType windowType;
        if (hour >= MORNING_START && hour < MORNING_END) {
            windowType = WindowType.MORNING;
        } else if (hour >= EVENING_START && hour < EVENING_END) {
            windowType = WindowType.EVENING;
        } else {
            throw new InvalidSubmissionWindowException("Reading timestamp is outside submission windows (6 AM - 12 PM or 6 PM - 10 PM)");
        }

        LocalDate localSubmissionDate = patientLocalTime.toLocalDate();

        boolean exists = bpReadingRepository.existsByPatientAndSubmissionLocalDateAndWindowType(
                patient, localSubmissionDate, windowType
        );
        if (exists) {
            throw new DuplicateReadingException("Duplicate submission for patient " + patient.getUuid() + " on " + localSubmissionDate + " in " + windowType + " window"
            );
        }

        BPReading reading = new BPReading();
        reading.setPatient(patient);
        reading.setReadingTimestampUtc(utcTimestamp.toLocalDateTime());
        reading.setSubmissionLocalDate(localSubmissionDate);
        reading.setWindowType(windowType);
        reading.setSystolic(request.getSystolic());
        reading.setDiastolic(request.getDiastolic());

        BPReading savedReading = bpReadingRepository.save(reading);

        updateAdherenceSummary(patient, localSubmissionDate, windowType);

        log.info("Reading saved successfully for patient {} on {} in {} window",
                patient.getUuid(), localSubmissionDate, windowType);

        return modelMapper.map(savedReading,ReadingResponse.class);
    }

    private void updateAdherenceSummary(Patient patient, LocalDate date, WindowType windowType) {
        DailyAdherenceSummary summary = summaryRepository.findByPatientAndSummaryDate(patient, date)
                .orElseGet(() -> {
                    DailyAdherenceSummary newSummary = new DailyAdherenceSummary();
                    newSummary.setPatient(patient);
                    newSummary.setSummaryDate(date);
                    newSummary.setMorningSubmitted(false);
                    newSummary.setEveningSubmitted(false);
                    newSummary.setIsFullyAdherent(false);
                    return newSummary;
                });

        if (windowType == WindowType.MORNING) {
            summary.setMorningSubmitted(true);
        } else {
            summary.setEveningSubmitted(true);
        }

        if (summary.getMorningSubmitted() && summary.getEveningSubmitted()) {
            summary.setIsFullyAdherent(true);
        }

        summaryRepository.save(summary);
    }

    public AdherenceReportResponse getAdherenceReport(String patientUuid) {

        Patient patient = patientRepository.findByUuid(patientUuid)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with UUID: " + patientUuid));

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDate = today.minusDays(30);
        LocalDate endDate = today.minusDays(1);

        if (startDate.isAfter(patient.getEnrollmentDate())) {
            startDate = patient.getEnrollmentDate();
        }

        List<DailyAdherenceSummary> summaries = summaryRepository.findAllByPatientAndSummaryDateBetween(patient, startDate, endDate);

        int totalExpected = 0;
        int missed = 0;

        Map<LocalDate, DailyAdherenceSummary> summaryMap = new HashMap<>();
        for (DailyAdherenceSummary s : summaries) {
            summaryMap.put(s.getSummaryDate(), s);
        }

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            totalExpected += 2;

            DailyAdherenceSummary summary = summaryMap.get(current);
            if (summary == null) {
                missed += 2;
            } else {
                if (!summary.getMorningSubmitted()) missed++;
                if (!summary.getEveningSubmitted()) missed++;
            }
            current = current.plusDays(1);
        }

        double adherencePercentage = totalExpected > 0 ? ((double) (totalExpected - missed) / totalExpected) * 100 : 0.0;

        DailyAdherenceSummary todaySummary = summaryRepository.findByPatientAndSummaryDate(patient, today)
                .orElse(null);
        Boolean isFullyAdherentToday = todaySummary != null && todaySummary.getIsFullyAdherent();

        String dateRange = startDate.format(DateTimeFormatter.ISO_LOCAL_DATE) +
                " to " + endDate.format(DateTimeFormatter.ISO_LOCAL_DATE);

        return new AdherenceReportResponse(
                patientUuid,
                dateRange,
                totalExpected,
                missed,
                Math.round(adherencePercentage * 100.0) / 100.0,
                isFullyAdherentToday
        );
    }
}