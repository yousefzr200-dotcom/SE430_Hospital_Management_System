package com.se430.hms.service;

import com.se430.hms.model.MedicalRecord;
import com.se430.hms.model.MedicalRecord.Visit;
import com.se430.hms.model.Patient;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.PatientRepository;
import com.se430.hms.repository.PrescriptionRepository;
import com.se430.hms.util.BusinessRuleException;
import java.util.List;

public class MedicalRecordService {

    private final PatientRepository patients;
    private final AppointmentRepository appointments;
    private final PrescriptionRepository prescriptions;

    public MedicalRecordService(PatientRepository patients, AppointmentRepository appointments,
                                PrescriptionRepository prescriptions) {
        this.patients = patients;
        this.appointments = appointments;
        this.prescriptions = prescriptions;
    }

    public OperationResult<MedicalRecord> view(long patientId) {
        Patient patient = patients.findById(patientId)
                .orElseThrow(() -> new BusinessRuleException("Patient not found"));
        List<Visit> visits = appointments.findByPatient(patientId).stream()
                .map(visit -> new Visit(visit, prescriptions.findByAppointment(visit.id())))
                .toList();
        String message = visits.isEmpty() ? "No medical records found" : visits.size() + " visit(s) found";
        return new OperationResult<>(new MedicalRecord(patient, visits), message);
    }
}
