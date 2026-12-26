package com.se430.hms.util;

/** Base type for every failure whose message is safe to show to the user. */
public class HospitalException extends RuntimeException {

    public HospitalException(String message) {
        super(message);
    }

    public HospitalException(String message, Throwable cause) {
        super(message, cause);
    }
}
