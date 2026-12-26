package com.se430.hms.support;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.ApplicationContext;
import com.se430.hms.database.Database;
import com.se430.hms.model.Appointment;
import com.se430.hms.model.BloodType;
import com.se430.hms.model.Department;
import com.se430.hms.model.Doctor;
import com.se430.hms.model.Gender;
import com.se430.hms.model.Invoice;
import com.se430.hms.model.Patient;
import com.se430.hms.util.HospitalException;
import com.se430.hms.util.Money;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.StringJoiner;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base of the 20 requirement test classes. Every test starts with an empty in-memory database and a clock
 * fixed at {@link #NOW}. Documented cases go through {@link #partition}, {@link #boundary},
 * {@link #statement} or {@link #branch}, which run the case, record it and compare the outputs.
 */
@ExtendWith(TestCaseRecorder.class)
public abstract class RequirementTest {

    protected static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 10, 9, 0);
    protected static final LocalDate TODAY = NOW.toLocalDate();
    protected static final LocalDateTime TOMORROW_AT_TEN = LocalDateTime.of(2027, 1, 11, 10, 0);
    protected static final long UNKNOWN_ID = 999;

    private static final int LONG_TEXT = 40;

    private final int requirement;
    protected MutableClock clock;
    protected ApplicationContext context;

    protected RequirementTest(int requirement) {
        this.requirement = requirement;
    }

    @BeforeEach
    void openEmptyHospital() {
        clock = new MutableClock(NOW);
        context = new ApplicationContext(Database.inMemory(), clock);
    }

    @AfterEach
    void closeHospital() {
        context.close();
    }

    // ---- documented test cases ----

    protected void partition(String id, String condition, String input, String expected,
                             Supplier<String> operation) {
        check(Technique.EQUIVALENCE_PARTITIONING, id, condition, input, expected, operation);
    }

    protected void boundary(String id, String condition, String input, String expected,
                            Supplier<String> operation) {
        check(Technique.BOUNDARY_VALUE_ANALYSIS, id, condition, input, expected, operation);
    }

    protected void statement(String id, String condition, String input, String expected,
                             Supplier<String> operation) {
        check(Technique.STATEMENT_COVERAGE, id, condition, input, expected, operation);
    }

    protected void branch(String id, String condition, String input, String expected,
                          Supplier<String> operation) {
        check(Technique.BRANCH_COVERAGE, id, condition, input, expected, operation);
    }

    /** The output of an operation is its message, or the message of the error it raised. */
    protected static String outcomeOf(Supplier<String> operation) {
        try {
            return operation.get();
        } catch (HospitalException e) {
            return e.getMessage();
        }
    }

    /** Describes inputs as {@code name=value} pairs and shortens long values. */
    protected static String input(Object... namesAndValues) {
        StringJoiner text = new StringJoiner(", ");
        for (int i = 0; i < namesAndValues.length; i += 2) {
            text.add(namesAndValues[i] + "=" + describe(namesAndValues[i + 1]));
        }
        return text.toString();
    }

    private void check(Technique technique, String id, String condition, String input, String expected,
                       Supplier<String> operation) {
        String actual = outcomeOf(operation);
        TestCaseRecorder.add(new ExecutedCase(requirement, technique, id, condition, input, actual, expected,
                expected.equals(actual)));
        assertEquals(expected, actual, id + ": " + condition);
    }

    private static String describe(Object value) {
        if (!(value instanceof String text)) {
            return String.valueOf(value);
        }
        return text.length() <= LONG_TEXT
                ? '"' + text + '"'
                : "\"%s...\" (%d characters)".formatted(text.substring(0, 8), text.length());
    }

    // ---- fixtures ----

    protected static String letters(int length) {
        return "a".repeat(length);
    }

    protected static Patient newPatient(String name, String nationalId) {
        return new Patient(0, name, nationalId, LocalDate.of(1990, 5, 20), Gender.FEMALE, "0791234567",
                BloodType.A_POSITIVE, "Irbid");
    }

    protected Patient savedPatient() {
        return context.patients().add(newPatient("Sara Haddad", "1234567890")).value();
    }

    /** Saves patients named "Patient A", "Patient B" and so on. */
    protected void savePatients(int count) {
        for (int i = 0; i < count; i++) {
            context.patients().add(newPatient("Patient " + (char) ('A' + i), "%010d".formatted(i + 1)));
        }
    }

    protected Department savedDepartment() {
        return context.departments().findAll().stream().findFirst()
                .orElseGet(() -> context.departments().add("Cardiology", "Heart care").value());
    }

    protected Doctor newDoctor(String name, String email) {
        return new Doctor(0, name, email, "0781234567", savedDepartment(), "Cardiologist", Money.of("50"));
    }

    protected Doctor savedDoctor() {
        return context.doctors().add(newDoctor("Omar Nasser", "omar@hospital.test")).value();
    }

    protected Appointment savedAppointment() {
        return context.appointments()
                .book(savedPatient().id(), savedDoctor().id(), TOMORROW_AT_TEN, "Regular checkup").value();
    }

    protected Appointment completedAppointment() {
        Appointment appointment = savedAppointment();
        context.prescriptions().add(appointment.id(), "Influenza", "Paracetamol", "500 mg", 5, "");
        return appointment;
    }

    /** An unpaid invoice of 50.00. */
    protected Invoice savedInvoice() {
        return context.invoices().generate(completedAppointment().id(), Money.ZERO, 0).value();
    }
}
