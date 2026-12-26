package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.AppointmentStatus;
import com.se430.hms.support.RequirementTest;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Every test starts with one appointment on 2027-01-11 at 10:00. */
@DisplayName("Requirement 16: Cancel Appointment")
class Req16CancelAppointmentTest extends RequirementTest {

    private static final String CANCELLED = "Appointment cancelled successfully";
    private static final String TOO_LATE = "Appointments must be cancelled at least 2 hours in advance";
    private static final String NOT_SCHEDULED = "Only scheduled appointments can be cancelled";

    private long appointmentId;

    Req16CancelAppointmentTest() {
        super(16);
    }

    @BeforeEach
    void bookAppointment() {
        appointmentId = savedAppointment().id();
    }

    private String cancel(long id) {
        return context.appointments().cancel(id).message();
    }

    private AppointmentStatus storedStatus() {
        return context.appointments().findAll().getFirst().status();
    }

    @Test
    void validPartition() {
        partition("EP-16-01", "Valid: scheduled appointment, one day ahead", input("id", appointmentId),
                CANCELLED, () -> cancel(appointmentId));
    }

    @Test
    void invalidPartitions() {
        partition("EP-16-02", "Invalid: appointment does not exist", input("id", UNKNOWN_ID),
                "Appointment not found", () -> cancel(UNKNOWN_ID));
        cancel(appointmentId);
        partition("EP-16-03", "Invalid: appointment is already cancelled", input("status", "Cancelled"),
                NOT_SCHEDULED, () -> cancel(appointmentId));
    }

    @Test
    void invalidPartitionForCompletedAppointment() {
        context.prescriptions().add(appointmentId, "Influenza", "Paracetamol", "500 mg", 5, "");
        partition("EP-16-04", "Invalid: appointment is completed", input("status", "Completed"),
                NOT_SCHEDULED, () -> cancel(appointmentId));
    }

    @Test
    void invalidPartitionForStartedAppointment() {
        clock.set(TOMORROW_AT_TEN.plusHours(3));
        partition("EP-16-05", "Invalid: appointment time has passed", input("now", "2027-01-11T13:00"),
                TOO_LATE, () -> cancel(appointmentId));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-16-01 | 2 hours and 1 minute before (just above minimum)  | 2027-01-11T07:59 | Appointment cancelled successfully
        BVA-16-02 | Exactly 2 hours before (minimum notice)           | 2027-01-11T08:00 | Appointment cancelled successfully
        BVA-16-03 | 1 hour and 59 minutes before (just below minimum) | 2027-01-11T08:01 | Appointments must be cancelled at least 2 hours in advance
        """)
    void boundaryValues(String id, String condition, LocalDateTime now, String expected) {
        clock.set(now);
        boundary(id, condition, input("start", TOMORROW_AT_TEN, "now", now), expected,
                () -> cancel(appointmentId));
    }

    @Test
    void boundaryIds() {
        boundary("BVA-16-04", "Appointment ID 0 (just below first ID 1)", input("id", 0),
                "Appointment not found", () -> cancel(0));
        boundary("BVA-16-05", "Appointment ID 1 (first ID)", input("id", appointmentId), CANCELLED,
                () -> cancel(appointmentId));
    }

    @Test
    void statements() {
        statement("ST-16-01", "requireAppointment(): throw for unknown appointment", input("id", UNKNOWN_ID),
                "Appointment not found", () -> cancel(UNKNOWN_ID));

        clock.set(TOMORROW_AT_TEN.minusHours(1));
        statement("ST-16-02", "cancel(): throw for late cancellation", input("now", "2027-01-11T09:00"),
                TOO_LATE, () -> cancel(appointmentId));
        assertEquals(AppointmentStatus.SCHEDULED, storedStatus());

        clock.set(NOW);
        statement("ST-16-03", "cancel(): the status is changed", input("now", NOW), CANCELLED,
                () -> cancel(appointmentId));
        assertEquals(AppointmentStatus.CANCELLED, storedStatus());

        statement("ST-16-04", "requireScheduled(): throw for cancelled appointment",
                input("status", "Cancelled"), NOT_SCHEDULED, () -> cancel(appointmentId));
    }

    @Test
    void branches() {
        branch("BR-16-01", "findById() is empty: TRUE", input("id", UNKNOWN_ID), "Appointment not found",
                () -> cancel(UNKNOWN_ID));
        clock.set(TOMORROW_AT_TEN.minusMinutes(30));
        branch("BR-16-02", "status != SCHEDULED: FALSE, less than 2 hours left: TRUE",
                input("now", "2027-01-11T09:30"), TOO_LATE, () -> cancel(appointmentId));
        clock.set(NOW);
        branch("BR-16-03", "less than 2 hours left: FALSE", input("now", NOW), CANCELLED,
                () -> cancel(appointmentId));
        branch("BR-16-04", "status != SCHEDULED: TRUE", input("status", "Cancelled"), NOT_SCHEDULED,
                () -> cancel(appointmentId));
    }
}
