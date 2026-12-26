package com.se430.hms;

import com.se430.hms.database.Database;
import com.se430.hms.repository.AppointmentRepository;
import com.se430.hms.repository.DepartmentRepository;
import com.se430.hms.repository.DoctorRepository;
import com.se430.hms.repository.InvoiceRepository;
import com.se430.hms.repository.PatientRepository;
import com.se430.hms.repository.PaymentRepository;
import com.se430.hms.repository.PrescriptionRepository;
import com.se430.hms.repository.UserRepository;
import com.se430.hms.service.AppointmentService;
import com.se430.hms.service.AuthService;
import com.se430.hms.service.DashboardService;
import com.se430.hms.service.DepartmentService;
import com.se430.hms.service.DoctorService;
import com.se430.hms.service.InvoiceService;
import com.se430.hms.service.MedicalRecordService;
import com.se430.hms.service.PatientService;
import com.se430.hms.service.PaymentService;
import com.se430.hms.service.PrescriptionService;
import java.time.Clock;

/** Builds the repositories and services once and wires them together. */
public class ApplicationContext implements AutoCloseable {

    private final Database database;
    private final Clock clock;
    private final UserRepository users;
    private final AppointmentRepository appointmentRepository;

    private final AuthService auth;
    private final PatientService patients;
    private final DoctorService doctors;
    private final DepartmentService departments;
    private final AppointmentService appointments;
    private final PrescriptionService prescriptions;
    private final MedicalRecordService medicalRecords;
    private final InvoiceService invoices;
    private final PaymentService payments;
    private final DashboardService dashboard;

    public ApplicationContext(Database database, Clock clock) {
        this.database = database;
        this.clock = clock;
        users = new UserRepository(database);
        appointmentRepository = new AppointmentRepository(database);
        PatientRepository patientRepository = new PatientRepository(database);
        DoctorRepository doctorRepository = new DoctorRepository(database);
        DepartmentRepository departmentRepository = new DepartmentRepository(database);
        PrescriptionRepository prescriptionRepository = new PrescriptionRepository(database);
        InvoiceRepository invoiceRepository = new InvoiceRepository(database);
        PaymentRepository paymentRepository = new PaymentRepository(database);

        auth = new AuthService(users, clock);
        patients = new PatientService(patientRepository, clock);
        doctors = new DoctorService(doctorRepository, departmentRepository);
        departments = new DepartmentService(departmentRepository);
        appointments = new AppointmentService(
                appointmentRepository, patientRepository, doctorRepository, clock);
        prescriptions = new PrescriptionService(
                database, prescriptionRepository, appointmentRepository, clock);
        medicalRecords = new MedicalRecordService(
                patientRepository, appointmentRepository, prescriptionRepository);
        invoices = new InvoiceService(invoiceRepository, appointmentRepository, doctorRepository, clock);
        payments = new PaymentService(paymentRepository, invoiceRepository, clock);
        dashboard = new DashboardService(
                patientRepository, doctorRepository, appointmentRepository, invoiceRepository, clock);
    }

    public Database database() {
        return database;
    }

    public Clock clock() {
        return clock;
    }

    public UserRepository users() {
        return users;
    }

    public AppointmentRepository appointmentRepository() {
        return appointmentRepository;
    }

    public AuthService auth() {
        return auth;
    }

    public PatientService patients() {
        return patients;
    }

    public DoctorService doctors() {
        return doctors;
    }

    public DepartmentService departments() {
        return departments;
    }

    public AppointmentService appointments() {
        return appointments;
    }

    public PrescriptionService prescriptions() {
        return prescriptions;
    }

    public MedicalRecordService medicalRecords() {
        return medicalRecords;
    }

    public InvoiceService invoices() {
        return invoices;
    }

    public PaymentService payments() {
        return payments;
    }

    public DashboardService dashboard() {
        return dashboard;
    }

    @Override
    public void close() {
        database.close();
    }
}
