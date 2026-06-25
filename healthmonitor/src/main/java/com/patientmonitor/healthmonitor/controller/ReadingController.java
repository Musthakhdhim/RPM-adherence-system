package com.patientmonitor.healthmonitor.controller;

import com.patientmonitor.healthmonitor.dto.AdherenceReportResponse;
import com.patientmonitor.healthmonitor.dto.ReadingRequest;
import com.patientmonitor.healthmonitor.dto.ReadingResponse;
import com.patientmonitor.healthmonitor.entity.BPReading;
import com.patientmonitor.healthmonitor.service.AdherenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/readings")
@RequiredArgsConstructor
@Tag(name = "Blood Pressure Readings", description = "APIs for submitting BP readings and checking adherence report fro monthly basis")
public class ReadingController {

    private final AdherenceService adherenceService;

    @PostMapping("/submit")
    @Operation(summary = "Submit a BP reading", description = "Accepts a reading and will validates against submission windows")
    public ResponseEntity<ReadingResponse> submitReading(@Valid @RequestBody ReadingRequest request) {
        ReadingResponse saved = adherenceService.submitReading(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/report/{patientUuid}")
    @Operation(summary = "Get 30-day adherence report", description = "Calculates missed submissions and adherence percentage")
    public ResponseEntity<AdherenceReportResponse> getReport(@PathVariable String patientUuid) {
        AdherenceReportResponse report = adherenceService.getAdherenceReport(patientUuid);
        return ResponseEntity.ok(report);
    }
}
