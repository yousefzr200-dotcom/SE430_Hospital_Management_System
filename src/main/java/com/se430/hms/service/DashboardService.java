package com.se430.hms.service;

import com.se430.hms.model.DashboardSummary;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.DoctorRepository;
import com.se430.hms.repository.InvoiceRepository;
import com.se430.hms.repository.PatientRepository;
import java.time.Clock;
import java.time.LocalDateTime;

public class DashboardService {

    private static final int UPCOMING_LIMIT = 8;

    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final InvoiceRepository invoices;
    private final Clock clock;

    public DashboardService(PatientRepository patients, DoctorRepository doctors,
                            AppointmentRepository appointments, InvoiceRepository invoices, Clock clock) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.invoices = invoices;
        this.clock = clock;
    }

    public DashboardSummary summary() {
        LocalDateTime now = LocalDateTime.now(clock);
        return new DashboardSummary(
                patients.count(),
                doctors.count(),
                appointments.countOn(now.toLocalDate()),
                invoices.outstandingBalance(),
                appointments.findUpcoming(now, UPCOMING_LIMIT));
    }
}
