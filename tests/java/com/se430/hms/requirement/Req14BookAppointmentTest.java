package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.support.RequirementTest;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** "Now" is 2027-01-10 09:00. */
@DisplayName("Requirement 14: Book Appointment")
class Req14BookAppointmentTest extends RequirementTest {

    private static final String REASON = "Regular checkup";

    private long patientId;
    private long doctorId;

    Req14BookAppointmentTest() {
        super(14);
    }

    @BeforeEach
    void savePatientAndDoctor() {
        patientId = savedPatient().id();
        doctorId = savedDoctor().id();
    }

    private String book(long patient, long doctor, LocalDateTime start, String reason) {
        return context.appointments().book(patient, doctor, start, reason).message();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-14-01 | Valid: free half-hour slot in working hours | 2027-01-11T10:30 | Regular checkup | Appointment booked successfully
        EP-14-02 | Invalid: date and time are missing          |                  | Regular checkup | Date and time is required
        EP-14-03 | Invalid: date is in the past                | 2027-01-05T10:00 | Regular checkup | Appointment must be in the future
        EP-14-04 | Invalid: date is too far ahead              | 2027-12-01T10:00 | Regular checkup | Appointment cannot be more than 90 days ahead
        EP-14-05 | Invalid: before working hours               | 2027-01-11T05:00 | Regular checkup | Appointment must start between 08:00 and 15:30
        EP-14-06 | Invalid: after working hours                | 2027-01-11T20:00 | Regular checkup | Appointment must start between 08:00 and 15:30
        EP-14-07 | Invalid: time is not a half-hour slot       | 2027-01-11T10:10 | Regular checkup | Appointment must start on the hour or half hour
        EP-14-08 | Invalid: reason is empty                    | 2027-01-11T10:00 | ''              | Reason is required
        """)
    void equivalencePartitions(String id, String condition, LocalDateTime start, String reason,
                               String expected) {
        partition(id, condition, input("start", start, "reason", reason), expected,
                () -> book(patientId, doctorId, start, reason));
    }

    @Test
    void equivalencePartitionsOfPeople() {
        partition("EP-14-09", "Invalid: patient does not exist", input("patient", UNKNOWN_ID),
                "Patient not found", () -> book(UNKNOWN_ID, doctorId, TOMORROW_AT_TEN, REASON));
        partition("EP-14-10", "Invalid: doctor does not exist", input("doctor", UNKNOWN_ID),
                "Doctor not found", () -> book(patientId, UNKNOWN_ID, TOMORROW_AT_TEN, REASON));

        book(patientId, doctorId, TOMORROW_AT_TEN, REASON);
        long otherPatient = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        long otherDoctor = context.doctors().add(newDoctor("Lina Khoury", "lina@hospital.test")).value().id();
        partition("EP-14-11", "Invalid: doctor is busy at this time",
                input("patient", otherPatient, "doctor", doctorId, "start", TOMORROW_AT_TEN),
                "Doctor already has an appointment at this time",
                () -> book(otherPatient, doctorId, TOMORROW_AT_TEN, REASON));
        partition("EP-14-12", "Invalid: patient is busy at this time",
                input("patient", patientId, "doctor", otherDoctor, "start", TOMORROW_AT_TEN),
                "Patient already has an appointment at this time",
                () -> book(patientId, otherDoctor, TOMORROW_AT_TEN, REASON));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-14-01 | Exactly now (just before the first future moment) | 2027-01-10T09:00 | Appointment must be in the future
        BVA-14-02 | Next slot after now                               | 2027-01-10T09:30 | Appointment booked successfully
        BVA-14-03 | Exactly 90 days ahead (maximum)                   | 2027-04-10T09:00 | Appointment booked successfully
        BVA-14-04 | Next slot after 90 days (just above maximum)      | 2027-04-10T09:30 | Appointment cannot be more than 90 days ahead
        BVA-14-05 | 07:59 (just before opening time 08:00)            | 2027-01-11T07:59 | Appointment must start between 08:00 and 15:30
        BVA-14-06 | 08:00 (first slot)                                | 2027-01-11T08:00 | Appointment booked successfully
        BVA-14-07 | 15:30 (last slot)                                 | 2027-01-11T15:30 | Appointment booked successfully
        BVA-14-08 | 15:31 (just after the last slot 15:30)            | 2027-01-11T15:31 | Appointment must start between 08:00 and 15:30
        """)
    void boundaryTimes(String id, String condition, LocalDateTime start, String expected) {
        boundary(id, condition, input("start", start), expected,
                () -> book(patientId, doctorId, start, REASON));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-14-09 | Reason length 2 (just below minimum 3)     | 2   | Reason must be between 3 and 200 characters
        BVA-14-10 | Reason length 3 (minimum)                  | 3   | Appointment booked successfully
        BVA-14-11 | Reason length 200 (maximum)                | 200 | Appointment booked successfully
        BVA-14-12 | Reason length 201 (just above maximum 200) | 201 | Reason must be between 3 and 200 characters
        """)
    void boundaryReasons(String id, String condition, int length, String expected) {
        String reason = letters(length);
        boundary(id, condition, input("reason", reason), expected,
                () -> book(patientId, doctorId, TOMORROW_AT_TEN, reason));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-14-01", "book(): the appointment is inserted as scheduled",
                input("patient", patientId, "doctor", doctorId, "start", TOMORROW_AT_TEN),
                "Appointment booked successfully",
                () -> book(patientId, doctorId, TOMORROW_AT_TEN, REASON));

        Appointment saved = context.appointments().findAll().getFirst();
        assertAll("saved appointment",
                () -> assertEquals(AppointmentStatus.SCHEDULED, saved.status()),
                () -> assertEquals(TOMORROW_AT_TEN, saved.start()),
                () -> assertEquals("Sara Haddad", saved.patientName()));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        ST-14-02 | book(): throw for unknown patient            | 999 | 1   | 2027-01-11T10:00 | Patient not found
        ST-14-03 | validateDetails(): throw for unknown doctor  | 1   | 999 | 2027-01-11T10:00 | Doctor not found
        ST-14-04 | validateStart(): throw for past time         | 1   | 1   | 2026-12-31T10:00 | Appointment must be in the future
        ST-14-05 | validateStart(): throw for distant date      | 1   | 1   | 2027-06-01T10:00 | Appointment cannot be more than 90 days ahead
        ST-14-06 | validateStart(): throw outside working hours | 1   | 1   | 2027-01-11T17:00 | Appointment must start between 08:00 and 15:30
        ST-14-07 | validateStart(): throw for uneven minutes    | 1   | 1   | 2027-01-11T10:45 | Appointment must start on the hour or half hour
        """)
    void statementsOfValidation(String id, String condition, long patient, long doctor, LocalDateTime start,
                                String expected) {
        statement(id, condition, input("patient", patient, "doctor", doctor, "start", start), expected,
                () -> book(patient, doctor, start, REASON));
    }

    @Test
    void statementsOfConflicts() {
        book(patientId, doctorId, TOMORROW_AT_TEN, REASON);
        long otherPatient = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        long otherDoctor = context.doctors().add(newDoctor("Lina Khoury", "lina@hospital.test")).value().id();
        statement("ST-14-08", "requireFreeSlot(): throw for busy doctor",
                input("patient", otherPatient, "doctor", doctorId),
                "Doctor already has an appointment at this time",
                () -> book(otherPatient, doctorId, TOMORROW_AT_TEN, REASON));
        statement("ST-14-09", "requireFreeSlot(): throw for busy patient",
                input("patient", patientId, "doctor", otherDoctor),
                "Patient already has an appointment at this time",
                () -> book(patientId, otherDoctor, TOMORROW_AT_TEN, REASON));
        assertEquals(1, context.appointments().findAll().size());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-14-01 | patient not found: TRUE                              | 999 | 1   | 2027-01-11T10:00 | Patient not found
        BR-14-02 | doctor not found: TRUE                               | 1   | 999 | 2027-01-11T10:00 | Doctor not found
        BR-14-03 | start after now: FALSE                               | 1   | 1   | 2027-01-10T08:00 | Appointment must be in the future
        BR-14-04 | start after now + 90 days: TRUE                      | 1   | 1   | 2027-04-11T09:00 | Appointment cannot be more than 90 days ahead
        BR-14-05 | time before 08:00: TRUE                              | 1   | 1   | 2027-01-12T07:30 | Appointment must start between 08:00 and 15:30
        BR-14-06 | time before 08:00: FALSE, time after 15:30: TRUE     | 1   | 1   | 2027-01-12T16:00 | Appointment must start between 08:00 and 15:30
        BR-14-07 | time is one of the daily slots: FALSE                | 1   | 1   | 2027-01-12T11:15 | Appointment must start on the hour or half hour
        BR-14-08 | every check passes, doctor and patient busy: FALSE   | 1   | 1   | 2027-01-12T11:30 | Appointment booked successfully
        """)
    void branches(String id, String condition, long patient, long doctor, LocalDateTime start,
                  String expected) {
        branch(id, condition, input("patient", patient, "doctor", doctor, "start", start), expected,
                () -> book(patient, doctor, start, REASON));
    }

    @Test
    void branchesOfConflicts() {
        long appointment = context.appointments().book(patientId, doctorId, TOMORROW_AT_TEN, REASON).value().id();
        long otherPatient = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        long otherDoctor = context.doctors().add(newDoctor("Lina Khoury", "lina@hospital.test")).value().id();
        branch("BR-14-09", "isDoctorBusy(): TRUE", input("patient", otherPatient, "doctor", doctorId),
                "Doctor already has an appointment at this time",
                () -> book(otherPatient, doctorId, TOMORROW_AT_TEN, REASON));
        branch("BR-14-10", "isDoctorBusy(): FALSE, isPatientBusy(): TRUE",
                input("patient", patientId, "doctor", otherDoctor),
                "Patient already has an appointment at this time",
                () -> book(patientId, otherDoctor, TOMORROW_AT_TEN, REASON));

        context.appointments().cancel(appointment);
        branch("BR-14-11", "isDoctorBusy(): FALSE because the earlier appointment was cancelled",
                input("patient", otherPatient, "doctor", doctorId), "Appointment booked successfully",
                () -> book(otherPatient, doctorId, TOMORROW_AT_TEN, REASON));
    }
}
