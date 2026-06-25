package com.patientmonitor.healthmonitor.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReadingRequest {

    @NotNull(message = "Patient UUID is required .")
    private String patientUuid;

    @NotNull(message = "Reading timestamp is required")
    private OffsetDateTime readingTimestamp;

    @NotNull(message = "Systolic is required")
    @Min(value = 60, message = "Systolic must be between 60 and 250")
    @Max(value = 250, message = "Systolic must be between 60 and 250")
    private Integer systolic;

    @NotNull(message = "Diastolic is required")
    @Min(value = 40, message = "Diastolic must be between 40 and 160")
    @Max(value = 160, message = "Diastolic must be between 40 and 160")
    private Integer diastolic;

}