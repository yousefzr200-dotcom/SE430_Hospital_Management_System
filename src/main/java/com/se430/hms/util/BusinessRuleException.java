package com.se430.hms.util;

/** Raised when well-formed input is refused because of the current state of the system. */
public class BusinessRuleException extends HospitalException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
