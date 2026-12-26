package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Appointment;
import com.se430.hms.support.RequirementTest;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every test starts with one appointment on 2027-01-11 at 10:00. "Now" is 2027-01-10 09:00. */
@DisplayName("Requirement 15: Update Appointment")
class Req15UpdateAppointmentTest extends RequirementTest {

    private static final String REASON = "Follow-up visit";
    private static final LocalDateTime NEW_START = LocalDateTime.of(2027, 1, 12, 11, 0);

    private Appointment appointment;

    Req15UpdateAppointmentTest() {
        super(15);
    }

    @BeforeEach
    void bookAppointment() {
        appointment = savedAppointment();
    }

    private String update(long id, long doctorId, LocalDateTime start, String reason) {
        return context.appointments().update(id, doctorId, start, reason).message();
    }

    private String moveTo(LocalDateTime start) {
        return update(appointment.id(), appointment.doctorId(), start, REASON);
    }

    private void complete() {
        context.prescriptions().add(appointment.id(), "Influenza", "Paracetamol", "500 mg", 5, "");
    }

    /** Books a second patient with the same doctor at {@link #NEW_START}. */
    private void occupyNewStart() {
        long other = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        context.appointments().book(other, appointment.doctorId(), NEW_START, REASON);
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-15-01 | Valid: move to another free slot    | 2027-01-12T11:00 | Follow-up visit | Appointment updated successfully
        EP-15-02 | Valid: keep the time, change reason | 2027-01-11T10:00 | New symptoms    | Appointment updated successfully
        EP-15-03 | Invalid: move to the past           | 2027-01-01T10:00 | Follow-up visit | Appointment must be in the future
        EP-15-04 | Invalid: move outside working hours | 2027-01-12T18:00 | Follow-up visit | Appointment must start between 08:00 and 15:30
        EP-15-05 | Invalid: reason is empty            | 2027-01-12T11:00 | ''              | Reason is required
        """)
    void equivalencePartitions(String id, String condition, LocalDateTime start, String reason,
                               String expected) {
        partition(id, condition, input("id", appointment.id(), "start", start, "reason", reason), expected,
                () -> update(appointment.id(), appointment.doctorId(), start, reason));
    }

    @Test
    void equivalencePartitionsOfState() {
        partition("EP-15-06", "Invalid: appointment does not exist", input("id", UNKNOWN_ID),
                "Appointment not found",
                () -> update(UNKNOWN_ID, appointment.doctorId(), NEW_START, REASON));
        occupyNewStart();
        partition("EP-15-07", "Invalid: doctor is busy at the new time", input("start", NEW_START),
                "Doctor already has an appointment at this time", () -> moveTo(NEW_START));
        complete();
        partition("EP-15-08", "Invalid: appointment is completed", input("status", "Completed"),
                "Only scheduled appointments can be updated", () -> moveTo(NEW_START));
    }

    @Test
    void equivalencePartitionForCancelledAppointment() {
        context.appointments().cancel(appointment.id());
        partition("EP-15-09", "Invalid: appointment is cancelled", input("status", "Cancelled"),
                "Only scheduled appointments can be updated", () -> moveTo(NEW_START));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-15-01 | Exactly now (just before the first future moment) | 2027-01-10T09:00 | Appointment must be in the future
        BVA-15-02 | Next slot after now                               | 2027-01-10T09:30 | Appointment updated successfully
        BVA-15-03 | Exactly 90 days ahead (maximum)                   | 2027-04-10T09:00 | Appointment updated successfully
        BVA-15-04 | Next slot after 90 days (just above maximum)      | 2027-04-10T09:30 | Appointment cannot be more than 90 days ahead
        BVA-15-05 | 07:59 (just before opening time 08:00)            | 2027-01-12T07:59 | Appointment must start between 08:00 and 15:30
        BVA-15-06 | 08:00 (first slot)                                | 2027-01-12T08:00 | Appointment updated successfully
        BVA-15-07 | 15:30 (last slot)                                 | 2027-01-12T15:30 | Appointment updated successfully
        BVA-15-08 | 15:31 (just after the last slot 15:30)            | 2027-01-12T15:31 | Appointment must start between 08:00 and 15:30
        """)
    void boundaryTimes(String id, String condition, LocalDateTime start, String expected) {
        boundary(id, condition, input("start", start), expected, () -> moveTo(start));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-15-09 | Reason length 2 (just below minimum 3)     | 2   | Reason must be between 3 and 200 characters
        BVA-15-10 | Reason length 3 (minimum)                  | 3   | Appointment updated successfully
        BVA-15-11 | Reason length 200 (maximum)                | 200 | Appointment updated successfully
        BVA-15-12 | Reason length 201 (just above maximum 200) | 201 | Reason must be between 3 and 200 characters
        """)
    void boundaryReasons(String id, String condition, int length, String expected) {
        String reason = letters(length);
        boundary(id, condition, input("reason", reason), expected,
                () -> update(appointment.id(), appointment.doctorId(), NEW_START, reason));
    }

    @Test
    void statementsOfSuccessfulPath() {
        long newDoctor = context.doctors().add(newDoctor("Lina Khoury", "lina@hospital.test")).value().id();
        statement("ST-15-01", "update(): doctor, time and reason are changed",
                input("id", appointment.id(), "doctor", newDoctor, "start", NEW_START),
                "Appointment updated successfully",
                () -> update(appointment.id(), newDoctor, NEW_START, REASON));

        Appointment stored = context.appointments().findAll().getFirst();
        assertAll("stored appointment",
                () -> assertEquals("Lina Khoury", stored.doctorName()),
                () -> assertEquals(NEW_START, stored.start()),
                () -> assertEquals(REASON, stored.reason()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-15-02", "requireAppointment(): throw for unknown appointment", input("id", UNKNOWN_ID),
                "Appointment not found",
                () -> update(UNKNOWN_ID, appointment.doctorId(), NEW_START, REASON));
        statement("ST-15-03", "validateDetails(): throw for unknown doctor", input("doctor", UNKNOWN_ID),
                "Doctor not found", () -> update(appointment.id(), UNKNOWN_ID, NEW_START, REASON));
        complete();
        statement("ST-15-04", "requireScheduled(): throw for completed appointment",
                input("status", "Completed"), "Only scheduled appointments can be updated",
                () -> moveTo(NEW_START));
    }

    @Test
    void branches() {
        branch("BR-15-01", "findById() is empty: TRUE", input("id", UNKNOWN_ID), "Appointment not found",
                () -> update(UNKNOWN_ID, appointment.doctorId(), NEW_START, REASON));
        branch("BR-15-02", "status != SCHEDULED: FALSE, isDoctorBusy(): FALSE (own slot is ignored)",
                input("start", TOMORROW_AT_TEN), "Appointment updated successfully",
                () -> moveTo(TOMORROW_AT_TEN));
        occupyNewStart();
        branch("BR-15-03", "isDoctorBusy(): TRUE", input("start", NEW_START),
                "Doctor already has an appointment at this time", () -> moveTo(NEW_START));
        context.appointments().cancel(appointment.id());
        branch("BR-15-04", "status != SCHEDULED: TRUE", input("status", "Cancelled"),
                "Only scheduled appointments can be updated", () -> moveTo(TOMORROW_AT_TEN));
    }
}
