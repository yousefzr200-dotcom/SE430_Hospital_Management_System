package com.se430.hms.util;

/** Raised when a single input value is missing or malformed. */
public class ValidationException extends HospitalException {

    public ValidationException(String message) {
        super(message);
    }
}
