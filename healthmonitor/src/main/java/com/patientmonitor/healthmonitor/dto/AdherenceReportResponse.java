package com.patientmonitor.healthmonitor.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdherenceReportResponse {

    private String patientUuid;
    private String reportDateRange;
    private Integer totalExpectedSubmissions;
    private Integer missedSubmissions;
    private Double adherencePercentage;
    private Boolean isFullyAdherentToday;
}
