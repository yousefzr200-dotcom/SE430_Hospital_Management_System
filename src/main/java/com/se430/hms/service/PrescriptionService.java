package com.se430.hms.service;

import com.se430.hms.database.Database;
import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.model.Prescription;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.PrescriptionRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class PrescriptionService {

    public static final int DIAGNOSIS_MIN = 3;
    public static final int DIAGNOSIS_MAX = 200;
    public static final int MEDICATION_MIN = 2;
    public static final int MEDICATION_MAX = 100;
    public static final int DOSAGE_MIN = 2;
    public static final int DOSAGE_MAX = 50;
    public static final int DURATION_MIN = 1;
    public static final int DURATION_MAX = 90;
    public static final int INSTRUCTIONS_MAX = 200;

    private final Database database;
    private final PrescriptionRepository prescriptions;
    private final AppointmentRepository appointments;
    private final Clock clock;

    public PrescriptionService(Database database, PrescriptionRepository prescriptions,
                               AppointmentRepository appointments, Clock clock) {
        this.database = database;
        this.prescriptions = prescriptions;
        this.appointments = appointments;
        this.clock = clock;
    }

    /** Saves the prescription and marks its appointment as completed in one transaction. */
    public OperationResult<Prescription> add(long appointmentId, String diagnosis, String medication,
                                             String dosage, int durationDays, String instructions) {
        Appointment appointment = appointments.findById(appointmentId)
                .orElseThrow(() -> new BusinessRuleException("Appointment not found"));
        if (appointment.status() == AppointmentStatus.CANCELLED) {
            throw new BusinessRuleException("Cancelled appointments cannot receive a prescription");
        }
        Prescription prescription = new Prescription(
                0,
                appointmentId,
                Validator.text("Diagnosis", diagnosis, DIAGNOSIS_MIN, DIAGNOSIS_MAX),
                Validator.text("Medication", medication, MEDICATION_MIN, MEDICATION_MAX),
                Validator.text("Dosage", dosage, DOSAGE_MIN, DOSAGE_MAX),
                Validator.range("Duration in days", durationDays, DURATION_MIN, DURATION_MAX),
                Validator.optionalText("Instructions", instructions, INSTRUCTIONS_MAX),
                LocalDate.now(clock));
        database.inTransaction(() -> {
            prescriptions.insert(prescription);
            appointments.updateStatus(appointmentId, AppointmentStatus.COMPLETED);
        });
        return new OperationResult<>(prescription, "Prescription added successfully");
    }

    public List<Prescription> findAll() {
        return prescriptions.findAll();
    }
}
