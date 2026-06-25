package com.patientmonitor.healthmonitor.exception;

public class InvalidSubmissionWindowException extends RuntimeException {
    public InvalidSubmissionWindowException(String message) {
        super(message);
    }
}