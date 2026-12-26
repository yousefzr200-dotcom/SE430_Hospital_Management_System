package com.se430.hms.model;

import java.math.BigDecimal;

/** A doctor. An id of 0 means the record has not been saved yet. */
public record Doctor(long id, String fullName, String email, String phone, Department department,
                     String specialization, BigDecimal consultationFee) {

    public Doctor withId(long newId) {
        return new Doctor(newId, fullName, email, phone, department, specialization, consultationFee);
    }
}
