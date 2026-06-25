package com.patientmonitor.healthmonitor.dto;

import com.patientmonitor.healthmonitor.entity.PatientStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientResponse {

    private Long id;
    private String uuid;
    private String timezoneOffset;
    private PatientStatus status;
    private LocalDate enrollmentDate;
}