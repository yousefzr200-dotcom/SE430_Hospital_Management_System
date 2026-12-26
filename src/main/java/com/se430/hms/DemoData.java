package com.se430.hms;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.model.BloodType;
import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Gender;
import com.se430.hms.model.Invoice;
import com.se430.hms.model.Patient;
import com.se430.hms.model.PaymentMethod;
import com.se430.hms.model.Role;
import com.se430.hms.util.Money;
import com.se430.hms.util.PasswordHasher;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Fills an empty database with fictitious records so that every screen has something to show. */
public final class DemoData {

    /** Sign-in for the demonstration account. It protects nothing but invented data. */
    public static final String ADMIN_EMAIL = "admin@hospital.test";
    public static final String ADMIN_PASSWORD = "Admin@123";

    private final ApplicationContext context;
    private final LocalDate today;

    private DemoData(ApplicationContext context) {
        this.context = context;
        this.today = LocalDate.now(context.clock());
    }

    public static void loadIfEmpty(ApplicationContext context) {
        if (context.users().count() == 0) {
            new DemoData(context).load();
        }
    }

    private void load() {
        context.users().insert("System Administrator", ADMIN_EMAIL,
                PasswordHasher.hash(ADMIN_PASSWORD), Role.ADMIN);

        Department cardiology = department("Cardiology", "Heart and blood vessel care");
        Department pediatrics = department("Pediatrics", "Care for infants, children and teenagers");
        Department orthopedics = department("Orthopedics", "Bones, joints and muscles");
        Department neurology = department("Neurology", "Brain, spine and nervous system");
        department("Radiology", "Medical imaging");

        Doctor haddad = doctor("Lina Haddad", "0790000101", cardiology, "Interventional Cardiology", "45");
        Doctor nasser = doctor("Omar Nasser", "0790000102", pediatrics, "General Pediatrics", "25");
        Doctor khoury = doctor("Maya Khoury", "0790000103", orthopedics, "Sports Medicine", "35.50");
        Doctor saleh = doctor("Tariq Saleh", "0790000104", neurology, "Epilepsy", "60");
        doctor("Rana Aziz", "0790000105", cardiology, "Heart Failure", "50");

        List<Patient> patients = List.of(
                patient("Ahmad Sample", "9900000001", 1985, Gender.MALE, BloodType.A_POSITIVE, "Irbid"),
                patient("Dana Example", "9900000002", 1992, Gender.FEMALE, BloodType.O_NEGATIVE, "Amman"),
                patient("Fadi Placeholder", "9900000003", 1970, Gender.MALE, BloodType.B_POSITIVE, "Zarqa"),
                patient("Hala Testcase", "9900000004", 2001, Gender.FEMALE, BloodType.AB_POSITIVE, "Irbid"),
                patient("Jad Mockdata", "9900000005", 2015, Gender.MALE, BloodType.O_POSITIVE, "Salt"),
                patient("Kareem Fixture", "9900000006", 1958, Gender.MALE, BloodType.A_NEGATIVE, "Aqaba"),
                patient("Leen Dummy", "9900000007", 2019, Gender.FEMALE, BloodType.UNKNOWN, "Amman"),
                patient("Nour Specimen", "9900000008", 1979, Gender.FEMALE, BloodType.B_NEGATIVE, "Jerash"),
                patient("Rami Stub", "9900000009", 1966, Gender.MALE, BloodType.O_POSITIVE, "Madaba"),
                patient("Salma Draft", "9900000010", 1998, Gender.FEMALE, BloodType.A_POSITIVE, "Irbid"),
                patient("Yara Demo", "9900000011", 1989, Gender.FEMALE, BloodType.O_POSITIVE, "Ajloun"),
                patient("Zaid Prototype", "9900000012", 2008, Gender.MALE, BloodType.AB_NEGATIVE, "Karak"));

        long checkup = visit(patients.get(0), haddad, -21, 9, "Chest pain follow-up");
        long fever = visit(patients.get(4), nasser, -14, 10, "High fever");
        long knee = visit(patients.get(3), khoury, -10, 11, "Knee injury");
        long headache = visit(patients.get(7), saleh, -5, 13, "Recurring headaches");
        visit(patients.get(0), saleh, -2, 12, "Dizziness");

        prescribe(checkup, "Mild hypertension", "Amlodipine", "5 mg once daily", 30, "Take in the morning");
        prescribe(fever, "Viral infection", "Paracetamol", "250 mg every 6 hours", 5, "Drink plenty of fluids");
        prescribe(knee, "Ligament sprain", "Ibuprofen", "400 mg twice daily", 7, "Take after meals");
        prescribe(headache, "Migraine", "Sumatriptan", "50 mg when needed", 10, "At most two tablets a day");

        Invoice checkupInvoice = context.invoices().generate(checkup, Money.of("30"), 10).value();
        Invoice feverInvoice = context.invoices().generate(fever, Money.ZERO, 0).value();
        context.invoices().generate(knee, Money.of("80"), 0);
        context.payments().record(checkupInvoice.id(), checkupInvoice.total(), PaymentMethod.CARD);
        context.payments().record(feverInvoice.id(), Money.of("10"), PaymentMethod.CASH);

        book(patients.get(1), haddad, 1, 9, "Annual heart check");
        book(patients.get(5), khoury, 1, 10, "Shoulder pain");
        book(patients.get(10), nasser, 2, 11, "Vaccination advice");
        book(patients.get(8), saleh, 3, 8, "Memory assessment");
        Appointment withdrawn = book(patients.get(9), haddad, 4, 14, "Blood pressure review");
        context.appointments().cancel(withdrawn.id());
    }

    private Department department(String name, String description) {
        return context.departments().add(name, description).value();
    }

    private Doctor doctor(String name, String phone, Department department, String specialization, String fee) {
        String email = name.toLowerCase().replace(' ', '.') + "@hospital.test";
        return context.doctors()
                .add(new Doctor(0, name, email, phone, department, specialization, Money.of(fee)))
                .value();
    }

    private Patient patient(String name, String nationalId, int birthYear, Gender gender,
                            BloodType bloodType, String address) {
        String phone = "07800000" + nationalId.substring(8);
        return context.patients()
                .add(new Patient(0, name, nationalId, LocalDate.of(birthYear, 4, 15), gender, phone,
                        bloodType, address))
                .value();
    }

    /** Past visits go straight to the repository because the booking rules only accept future times. */
    private long visit(Patient patient, Doctor doctor, int dayOffset, int hour, String reason) {
        return context.appointmentRepository().insert(patient.id(), doctor.id(), at(dayOffset, hour), reason,
                AppointmentStatus.SCHEDULED);
    }

    private Appointment book(Patient patient, Doctor doctor, int dayOffset, int hour, String reason) {
        return context.appointments().book(patient.id(), doctor.id(), at(dayOffset, hour), reason).value();
    }

    private void prescribe(long appointmentId, String diagnosis, String medication, String dosage,
                           int days, String instructions) {
        context.prescriptions().add(appointmentId, diagnosis, medication, dosage, days, instructions);
    }

    private LocalDateTime at(int dayOffset, int hour) {
        return today.plusDays(dayOffset).atTime(hour, 0);
    }
}
