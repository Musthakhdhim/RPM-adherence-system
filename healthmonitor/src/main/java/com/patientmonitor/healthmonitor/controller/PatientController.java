package com.patientmonitor.healthmonitor.controller;

import com.patientmonitor.healthmonitor.dto.PatientRequest;
import com.patientmonitor.healthmonitor.dto.PatientResponse;
import com.patientmonitor.healthmonitor.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Tag(name = "Patient management", description = "APIs for managing all the patients")
public class PatientController {

    private final PatientService patientService;

    @PostMapping("/create")
    @Operation(summary = "Create a new patient", description = "Registers a new patient with uuid, timezone, and enrollment date")
    public ResponseEntity<PatientResponse> createPatient(@Valid @RequestBody PatientRequest request) {
        PatientResponse response = patientService.createPatient(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Get patient by uuid", description = "Retrieves patient details by their uid")
    public ResponseEntity<PatientResponse> getPatient(@PathVariable String uuid) {
        PatientResponse response = patientService.getPatientByUuid(uuid);
        return ResponseEntity.ok(response);
    }
}