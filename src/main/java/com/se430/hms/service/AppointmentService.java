package com.se430.hms.service;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.DoctorRepository;
import com.se430.hms.repository.PatientRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.ValidationException;
import com.se430.hms.util.Validator;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;

public class AppointmentService {

    public static final LocalTime FIRST_SLOT = LocalTime.of(8, 0);
    public static final LocalTime LAST_SLOT = LocalTime.of(15, 30);
    public static final int SLOT_MINUTES = 30;
    public static final int MAX_DAYS_AHEAD = 90;
    public static final int CANCEL_NOTICE_HOURS = 2;
    public static final int REASON_MIN = 3;
    public static final int REASON_MAX = 200;

    private final AppointmentRepository appointments;
    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final Clock clock;

    public AppointmentService(AppointmentRepository appointments, PatientRepository patients,
                              DoctorRepository doctors, Clock clock) {
        this.appointments = appointments;
        this.patients = patients;
        this.doctors = doctors;
        this.clock = clock;
    }

    public OperationResult<Appointment> book(long patientId, long doctorId, LocalDateTime start,
                                             String reason) {
        if (patients.findById(patientId).isEmpty()) {
            throw new BusinessRuleException("Patient not found");
        }
        String validReason = validateDetails(doctorId, start, reason);
        requireFreeSlot(patientId, doctorId, start, 0);
        long id = appointments.insert(patientId, doctorId, start, validReason, AppointmentStatus.SCHEDULED);
        return new OperationResult<>(requireAppointment(id), "Appointment booked successfully");
    }

    public OperationResult<Appointment> update(long id, long doctorId, LocalDateTime start, String reason) {
        Appointment appointment = requireAppointment(id);
        requireScheduled(appointment, "updated");
        String validReason = validateDetails(doctorId, start, reason);
        requireFreeSlot(appointment.patientId(), doctorId, start, id);
        appointments.update(id, doctorId, start, validReason);
        return new OperationResult<>(requireAppointment(id), "Appointment updated successfully");
    }

    public OperationResult<Appointment> cancel(long id) {
        Appointment appointment = requireAppointment(id);
        requireScheduled(appointment, "cancelled");
        LocalDateTime earliestStart = LocalDateTime.now(clock).plusHours(CANCEL_NOTICE_HOURS);
        if (appointment.start().isBefore(earliestStart)) {
            throw new BusinessRuleException("Appointments must be cancelled at least %d hours in advance"
                    .formatted(CANCEL_NOTICE_HOURS));
        }
        appointments.updateStatus(id, AppointmentStatus.CANCELLED);
        return new OperationResult<>(requireAppointment(id), "Appointment cancelled successfully");
    }

    public List<Appointment> findAll() {
        return appointments.findAll();
    }

    /** Appointments that can still receive a prescription. */
    public List<Appointment> findNotCancelled() {
        return appointments.findAll().stream()
                .filter(appointment -> appointment.status() != AppointmentStatus.CANCELLED)
                .toList();
    }

    public List<Appointment> findCompletedWithoutInvoice() {
        return appointments.findCompletedWithoutInvoice();
    }

    /** Every start time offered to the user, from the first to the last slot of the day. */
    public static List<LocalTime> dailySlots() {
        return Stream.iterate(FIRST_SLOT, slot -> !slot.isAfter(LAST_SLOT),
                slot -> slot.plusMinutes(SLOT_MINUTES)).toList();
    }

    private Appointment requireAppointment(long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Appointment not found"));
    }

    private void requireScheduled(Appointment appointment, String action) {
        if (appointment.status() != AppointmentStatus.SCHEDULED) {
            throw new BusinessRuleException("Only scheduled appointments can be " + action);
        }
    }

    private String validateDetails(long doctorId, LocalDateTime start, String reason) {
        if (doctors.findById(doctorId).isEmpty()) {
            throw new BusinessRuleException("Doctor not found");
        }
        validateStart(start);
        return Validator.text("Reason", reason, REASON_MIN, REASON_MAX);
    }

    private void validateStart(LocalDateTime start) {
        Validator.required("Date and time", start);
        LocalDateTime now = LocalDateTime.now(clock);
        if (!start.isAfter(now)) {
            throw new ValidationException("Appointment must be in the future");
        }
        if (start.isAfter(now.plusDays(MAX_DAYS_AHEAD))) {
            throw new ValidationException(
                    "Appointment cannot be more than %d days ahead".formatted(MAX_DAYS_AHEAD));
        }
        LocalTime time = start.toLocalTime();
        if (time.isBefore(FIRST_SLOT) || time.isAfter(LAST_SLOT)) {
            throw new ValidationException(
                    "Appointment must start between %s and %s".formatted(FIRST_SLOT, LAST_SLOT));
        }
        if (!dailySlots().contains(time)) {
            throw new ValidationException("Appointment must start on the hour or half hour");
        }
    }

    private void requireFreeSlot(long patientId, long doctorId, LocalDateTime start, long excludedId) {
        if (appointments.isDoctorBusy(doctorId, start, excludedId)) {
            throw new BusinessRuleException("Doctor already has an appointment at this time");
        }
        if (appointments.isPatientBusy(patientId, start, excludedId)) {
            throw new BusinessRuleException("Patient already has an appointment at this time");
        }
    }
}
