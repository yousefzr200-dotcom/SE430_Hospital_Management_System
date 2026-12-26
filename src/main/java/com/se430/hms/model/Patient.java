package com.se430.hms.model;

import java.time.LocalDate;

/** A patient. An id of 0 means the record has not been saved yet. */
public record Patient(long id, String fullName, String nationalId, LocalDate dateOfBirth, Gender gender,
                      String phone, BloodType bloodType, String address) {

    public Patient withId(long newId) {
        return new Patient(newId, fullName, nationalId, dateOfBirth, gender, phone, bloodType, address);
    }
}
