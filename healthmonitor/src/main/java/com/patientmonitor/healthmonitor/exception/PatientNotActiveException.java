package com.patientmonitor.healthmonitor.exception;

public class PatientNotActiveException extends RuntimeException {
    public PatientNotActiveException(String message) {
        super(message);
    }
}