package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.model.Prescription;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.NumberParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Each row changes one field of an otherwise valid prescription. */
@DisplayName("Requirement 17: Add Medical Prescription")
class Req17AddPrescriptionTest extends RequirementTest {

    private static final String ADDED = "Prescription added successfully";
    private static final String REFUSED = "Cancelled appointments cannot receive a prescription";

    private long appointmentId;

    Req17AddPrescriptionTest() {
        super(17);
    }

    @BeforeEach
    void bookAppointment() {
        appointmentId = savedAppointment().id();
    }

    private String add(long appointment, String field, String value) {
        return context.prescriptions().add(appointment,
                field.equals("diagnosis") ? value : "Influenza",
                field.equals("medication") ? value : "Paracetamol",
                field.equals("dosage") ? value : "500 mg twice daily",
                NumberParser.integer("Duration in days", field.equals("days") ? value : "7"),
                field.equals("instructions") ? value : "After meals").message();
    }

    private String add(String field, String value) {
        return add(appointmentId, field, value);
    }

    private AppointmentStatus storedStatus() {
        return context.appointments().findAll().getFirst().status();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-17-01 | Valid: all fields are correct             | days         | 7     | Prescription added successfully
        EP-17-02 | Valid: optional instructions are missing  | instructions |       | Prescription added successfully
        EP-17-03 | Invalid: diagnosis is empty               | diagnosis    | ''    | Diagnosis is required
        EP-17-04 | Invalid: medication is empty              | medication   | ''    | Medication is required
        EP-17-05 | Invalid: dosage is empty                  | dosage       | ''    | Dosage is required
        EP-17-06 | Invalid: duration is negative             | days         | -3    | Duration in days must be between 1 and 90
        EP-17-07 | Invalid: duration is too long             | days         | 365   | Duration in days must be between 1 and 90
        EP-17-08 | Invalid: duration is not a number         | days         | week  | Duration in days must be a whole number
        """)
    void equivalencePartitions(String id, String condition, String field, String value, String expected) {
        partition(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void equivalencePartitionsOfAppointment() {
        partition("EP-17-09", "Invalid: appointment does not exist", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> add(UNKNOWN_ID, "days", "7"));
        context.appointments().cancel(appointmentId);
        partition("EP-17-10", "Invalid: appointment is cancelled", input("status", "Cancelled"), REFUSED,
                () -> add("days", "7"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-17-01 | Duration 0 (just below minimum 1)   | 0  | Duration in days must be between 1 and 90
        BVA-17-02 | Duration 1 (minimum)                | 1  | Prescription added successfully
        BVA-17-03 | Duration 90 (maximum)               | 90 | Prescription added successfully
        BVA-17-04 | Duration 91 (just above maximum 90) | 91 | Duration in days must be between 1 and 90
        """)
    void boundaryDurations(String id, String condition, String days, String expected) {
        boundary(id, condition, input("days", days), expected, () -> add("days", days));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-17-05 | Diagnosis length 2 (just below minimum 3)        | diagnosis    | 2   | Diagnosis must be between 3 and 200 characters
        BVA-17-06 | Diagnosis length 3 (minimum)                     | diagnosis    | 3   | Prescription added successfully
        BVA-17-07 | Diagnosis length 200 (maximum)                   | diagnosis    | 200 | Prescription added successfully
        BVA-17-08 | Diagnosis length 201 (just above maximum 200)    | diagnosis    | 201 | Diagnosis must be between 3 and 200 characters
        BVA-17-09 | Medication length 1 (just below minimum 2)       | medication   | 1   | Medication must be between 2 and 100 characters
        BVA-17-10 | Medication length 2 (minimum)                    | medication   | 2   | Prescription added successfully
        BVA-17-11 | Medication length 100 (maximum)                  | medication   | 100 | Prescription added successfully
        BVA-17-12 | Medication length 101 (just above maximum 100)   | medication   | 101 | Medication must be between 2 and 100 characters
        BVA-17-13 | Dosage length 1 (just below minimum 2)           | dosage       | 1   | Dosage must be between 2 and 50 characters
        BVA-17-14 | Dosage length 2 (minimum)                        | dosage       | 2   | Prescription added successfully
        BVA-17-15 | Dosage length 50 (maximum)                       | dosage       | 50  | Prescription added successfully
        BVA-17-16 | Dosage length 51 (just above maximum 50)         | dosage       | 51  | Dosage must be between 2 and 50 characters
        BVA-17-17 | Instructions length 200 (maximum)                | instructions | 200 | Prescription added successfully
        BVA-17-18 | Instructions length 201 (just above maximum 200) | instructions | 201 | Instructions must be at most 200 characters
        """)
    void boundaryLengths(String id, String condition, String field, int length, String expected) {
        String value = letters(length);
        boundary(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-17-01", "add(): prescription saved and appointment completed",
                input("appointment", appointmentId, "days", "7"), ADDED, () -> add("days", "7"));

        Prescription saved = context.prescriptions().findAll().getFirst();
        assertAll("saved prescription",
                () -> assertEquals("Paracetamol", saved.medication()),
                () -> assertEquals(7, saved.durationDays()),
                () -> assertEquals(TODAY, saved.issuedOn()),
                () -> assertEquals(AppointmentStatus.COMPLETED, storedStatus()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-17-02", "add(): throw for unknown appointment", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> add(UNKNOWN_ID, "days", "7"));
        statement("ST-17-03", "range(): throw for duration out of range", input("days", "100"),
                "Duration in days must be between 1 and 90", () -> add("days", "100"));
        statement("ST-17-04", "NumberParser.integer(): catch NumberFormatException", input("days", "2.5"),
                "Duration in days must be a whole number", () -> add("days", "2.5"));
        assertEquals(AppointmentStatus.SCHEDULED, storedStatus(), "a refused prescription changes nothing");

        context.appointments().cancel(appointmentId);
        statement("ST-17-05", "add(): throw for cancelled appointment", input("status", "Cancelled"),
                REFUSED, () -> add("days", "7"));
    }

    @Test
    void branches() {
        branch("BR-17-01", "findById() is empty: TRUE", input("appointment", UNKNOWN_ID),
                "Appointment not found", () -> add(UNKNOWN_ID, "days", "7"));
        branch("BR-17-02", "days < 1: TRUE", input("days", "-1"),
                "Duration in days must be between 1 and 90", () -> add("days", "-1"));
        branch("BR-17-03", "days < 1: FALSE, days > 90: TRUE", input("days", "120"),
                "Duration in days must be between 1 and 90", () -> add("days", "120"));
        branch("BR-17-04", "status == CANCELLED: FALSE (scheduled), days in range",
                input("status", "Scheduled", "days", "10"), ADDED, () -> add("days", "10"));
        branch("BR-17-05", "status == CANCELLED: FALSE (completed)",
                input("status", "Completed", "days", "3"), ADDED, () -> add("days", "3"));
    }

    @Test
    void branchForCancelledAppointment() {
        context.appointments().cancel(appointmentId);
        branch("BR-17-06", "status == CANCELLED: TRUE", input("status", "Cancelled"), REFUSED,
                () -> add("days", "7"));
    }
}
