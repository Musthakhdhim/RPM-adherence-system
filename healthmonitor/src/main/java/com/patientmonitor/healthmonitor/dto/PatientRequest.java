package com.patientmonitor.healthmonitor.dto;


import com.patientmonitor.healthmonitor.entity.PatientStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientRequest {

//    @NotBlank(message = "Patient UUID is required")
    @Pattern(
            regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$",
            message = "Invalid UUID format"
    )
    private String uuid;

    @NotBlank(message = "Timezone offset is required")
    @Pattern(
            regexp = "^[+-](0[0-9]|1[0-8]):[0-5][0-9]$",
            message = "Invalid timezone offset. Must be between -18:00 and +18:00, e.g., +05:30"
    )
    @Schema(description = "Timezone offset defaiult= +05:30 for india)", defaultValue = "+05:30")
    private String timezoneOffset="+05:30";

    @NotNull(message = "Enrollment date is required")
    private LocalDate enrollmentDate;

    private PatientStatus status;
}