package com.patientmonitor.healthmonitor.service;

import com.patientmonitor.healthmonitor.dto.PatientRequest;
import com.patientmonitor.healthmonitor.dto.PatientResponse;

public interface PatientService {

    PatientResponse createPatient(PatientRequest request);
    PatientResponse getPatientByUuid(String uuid);

}