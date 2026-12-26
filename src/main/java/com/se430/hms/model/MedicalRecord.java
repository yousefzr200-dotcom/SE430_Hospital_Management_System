package com.se430.hms.model;

import java.util.List;

/** The complete history of one patient, newest visit first. */
public record MedicalRecord(Patient patient, List<Visit> visits) {

    public record Visit(Appointment appointment, List<Prescription> prescriptions) {
    }
}
