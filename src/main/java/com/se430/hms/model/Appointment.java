package com.se430.hms.model;

import java.time.LocalDateTime;

public record Appointment(long id, long patientId, String patientName, long doctorId, String doctorName,
                          LocalDateTime start, String reason, AppointmentStatus status) {
}
