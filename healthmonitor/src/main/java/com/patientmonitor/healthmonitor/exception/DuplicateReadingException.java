package com.patientmonitor.healthmonitor.exception;


public class DuplicateReadingException extends RuntimeException {
    public DuplicateReadingException(String message) {
        super(message);
    }
}