package com.se430.hms.model;

import java.time.LocalDate;

/** Diagnosis and medication given during an appointment. */
public record Prescription(long id, long appointmentId, String diagnosis, String medication, String dosage,
                           int durationDays, String instructions, LocalDate issuedOn) {
}
