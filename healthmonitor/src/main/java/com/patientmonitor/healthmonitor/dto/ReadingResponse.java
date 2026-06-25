package com.patientmonitor.healthmonitor.dto;

import com.patientmonitor.healthmonitor.entity.WindowType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReadingResponse {

    private Long id;
    private LocalDateTime readingTimestampUtc;
    private LocalDate submissionLocalDate;
    private WindowType windowType;
    private Integer systolic;
    private Integer diastolic;
}