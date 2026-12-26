package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Appointment;
import com.se430.hms.model.MedicalRecord;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Requirement 18: View Medical Records")
class Req18ViewMedicalRecordsTest extends RequirementTest {

    Req18ViewMedicalRecordsTest() {
        super(18);
    }

    private String view(long patientId) {
        return context.medicalRecords().view(patientId).message();
    }

    private Appointment bookAnother(Appointment first) {
        return context.appointments().book(first.patientId(), first.doctorId(),
                first.start().plusDays(1), "Follow-up visit").value();
    }

    @Test
    void validPartitions() {
        Appointment first = completedAppointment();
        partition("EP-18-01", "Valid: patient with one visit", input("patient", first.patientId()),
                "1 visit(s) found", () -> view(first.patientId()));
        bookAnother(first);
        partition("EP-18-02", "Valid: patient with several visits", input("patient", first.patientId()),
                "2 visit(s) found", () -> view(first.patientId()));
    }

    @Test
    void validPartitionWithoutVisits() {
        long id = savedPatient().id();
        partition("EP-18-03", "Valid: patient without visits", input("patient", id),
                "No medical records found", () -> view(id));
    }

    @Test
    void invalidPartitions() {
        savedPatient();
        partition("EP-18-04", "Invalid: patient does not exist", input("patient", UNKNOWN_ID),
                "Patient not found", () -> view(UNKNOWN_ID));
        partition("EP-18-05", "Invalid: patient ID is negative", input("patient", -1),
                "Patient not found", () -> view(-1));
    }

    @Test
    void boundaryOfPatientId() {
        long id = savedPatient().id();
        boundary("BVA-18-01", "Patient ID 0 (just below first ID 1)", input("patient", 0),
                "Patient not found", () -> view(0));
        boundary("BVA-18-02", "Patient ID 1 (first and last ID)", input("patient", id),
                "No medical records found", () -> view(id));
        boundary("BVA-18-03", "Patient ID 2 (just above last ID 1)", input("patient", id + 1),
                "Patient not found", () -> view(id + 1));
    }

    @Test
    void boundaryOfVisitCount() {
        long withoutVisits = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        long withVisit = completedAppointment().patientId();
        boundary("BVA-18-04", "0 visits (just below 1)", input("visits", 0), "No medical records found",
                () -> view(withoutVisits));
        boundary("BVA-18-05", "1 visit (minimum for a record)", input("visits", 1), "1 visit(s) found",
                () -> view(withVisit));
    }

    @Test
    void statements() {
        statement("ST-18-01", "view(): throw for unknown patient", input("patient", UNKNOWN_ID),
                "Patient not found", () -> view(UNKNOWN_ID));

        Appointment first = completedAppointment();
        bookAnother(first);
        statement("ST-18-02", "view(): visits and prescriptions are collected",
                input("patient", first.patientId()), "2 visit(s) found", () -> view(first.patientId()));

        MedicalRecord record = context.medicalRecords().view(first.patientId()).value();
        assertAll("medical record",
                () -> assertEquals("Sara Haddad", record.patient().fullName()),
                () -> assertEquals("Follow-up visit", record.visits().get(0).appointment().reason()),
                () -> assertEquals("Influenza", record.visits().get(1).prescriptions().getFirst().diagnosis()));
    }

    @Test
    void branches() {
        branch("BR-18-01", "findById() is empty: TRUE", input("patient", UNKNOWN_ID), "Patient not found",
                () -> view(UNKNOWN_ID));
        long withoutVisits = context.patients().add(newPatient("Omar Zaid", "5555555555")).value().id();
        branch("BR-18-02", "visits.isEmpty(): TRUE", input("visits", 0), "No medical records found",
                () -> view(withoutVisits));
        long withVisit = savedAppointment().patientId();
        branch("BR-18-03", "visits.isEmpty(): FALSE", input("visits", 1), "1 visit(s) found",
                () -> view(withVisit));
    }
}
