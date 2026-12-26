package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Requirement 6: Delete Patient")
class Req06DeletePatientTest extends RequirementTest {

    private static final String BLOCKED = "Patient has appointments and cannot be deleted";
    private static final String DELETED = "Patient deleted successfully";

    Req06DeletePatientTest() {
        super(6);
    }

    private String delete(long id) {
        return context.patients().delete(id).message();
    }

    @Test
    void validPartition() {
        long id = savedPatient().id();
        partition("EP-06-01", "Valid: patient without appointments", input("id", id), DELETED,
                () -> delete(id));
    }

    @Test
    void invalidPartitionForUnknownPatient() {
        partition("EP-06-02", "Invalid: patient does not exist", input("id", UNKNOWN_ID), "Patient not found",
                () -> delete(UNKNOWN_ID));
    }

    @Test
    void invalidPartitionForScheduledAppointment() {
        long id = savedAppointment().patientId();
        partition("EP-06-03", "Invalid: patient has a scheduled appointment",
                input("id", id, "appointment", "Scheduled"), BLOCKED, () -> delete(id));
    }

    @Test
    void invalidPartitionForMedicalHistory() {
        long id = completedAppointment().patientId();
        partition("EP-06-04", "Invalid: patient has medical history",
                input("id", id, "appointment", "Completed"), BLOCKED, () -> delete(id));
    }

    @Test
    void invalidPartitionForDeletedPatient() {
        long id = savedPatient().id();
        delete(id);
        partition("EP-06-05", "Invalid: patient was already deleted", input("id", id), "Patient not found",
                () -> delete(id));
    }

    @Test
    void boundaryOfPatientId() {
        long id = savedPatient().id();
        boundary("BVA-06-01", "Patient ID 0 (just below first ID 1)", input("id", 0), "Patient not found",
                () -> delete(0));
        boundary("BVA-06-02", "Patient ID 2 (just above last ID 1)", input("id", id + 1), "Patient not found",
                () -> delete(id + 1));
        boundary("BVA-06-03", "Patient ID 1 (first and last ID)", input("id", id), DELETED,
                () -> delete(id));
    }

    @Test
    void boundaryOfAppointmentCount() {
        long withAppointment = savedAppointment().patientId();
        long withoutAppointment = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        boundary("BVA-06-04", "0 appointments (maximum that allows deletion)", input("appointments", 0),
                DELETED, () -> delete(withoutAppointment));
        boundary("BVA-06-05", "1 appointment (just above maximum 0)", input("appointments", 1),
                BLOCKED, () -> delete(withAppointment));
    }

    @Test
    void statements() {
        statement("ST-06-01", "requirePatient(): throw for unknown patient", input("id", UNKNOWN_ID),
                "Patient not found", () -> delete(UNKNOWN_ID));

        long busy = savedAppointment().patientId();
        statement("ST-06-02", "delete(): throw for patient with appointments", input("id", busy), BLOCKED,
                () -> delete(busy));
        assertEquals(1, context.patients().findAll().size());

        long free = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        statement("ST-06-03", "delete(): the row is removed", input("id", free), DELETED, () -> delete(free));
        assertTrue(context.patients().search("Zaid").isEmpty());
    }

    @Test
    void branches() {
        long busy = savedAppointment().patientId();
        long free = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        branch("BR-06-01", "findById() is empty: TRUE", input("id", UNKNOWN_ID), "Patient not found",
                () -> delete(UNKNOWN_ID));
        branch("BR-06-02", "countAppointments() > 0: TRUE", input("id", busy, "appointments", 1), BLOCKED,
                () -> delete(busy));
        branch("BR-06-03", "countAppointments() > 0: FALSE", input("id", free, "appointments", 0), DELETED,
                () -> delete(free));
    }
}
