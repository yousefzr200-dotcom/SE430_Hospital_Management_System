package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Doctor;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 10: Update Doctor")
class Req10UpdateDoctorTest extends RequirementTest {

    private static final String OTHER_EMAIL = "lina@hospital.test";

    private long doctorId;

    Req10UpdateDoctorTest() {
        super(10);
    }

    @BeforeEach
    void saveTwoDoctors() {
        doctorId = savedDoctor().id();
        context.doctors().add(newDoctor("Lina Khoury", OTHER_EMAIL));
    }

    private String update(long id, String field, String value) {
        return context.doctors().update(DoctorFields.with(id, savedDepartment(), field, value)).message();
    }

    private Doctor stored() {
        return context.doctors().search("Nasser").getFirst();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-10-01 | Valid: new specialization               | specialization | Heart Surgery      | Doctor updated successfully
        EP-10-02 | Valid: email stays the same             | email          | omar@hospital.test | Doctor updated successfully
        EP-10-03 | Invalid: email belongs to someone else  | email          | lina@hospital.test | Doctor email is already registered
        EP-10-04 | Invalid: name contains digits           | name           | Omar 2             | Full name may contain only letters, spaces, dots, apostrophes and hyphens
        EP-10-05 | Invalid: phone is empty                 | phone          | ''                 | Phone number is required
        EP-10-06 | Invalid: fee is above the allowed range | fee            | 2000               | Consultation fee must be between 5.00 and 500.00
        EP-10-07 | Invalid: department does not exist      | department     | 999                | Department not found
        """)
    void equivalencePartitions(String id, String condition, String field, String value, String expected) {
        partition(id, condition, input("id", doctorId, field, value), expected,
                () -> update(doctorId, field, value));
    }

    @Test
    void equivalencePartitionForUnknownDoctor() {
        partition("EP-10-08", "Invalid: doctor does not exist", input("id", UNKNOWN_ID), "Doctor not found",
                () -> update(UNKNOWN_ID, "name", "Omar Nasser"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-10-01 | Doctor ID 0 (just below first ID 1)    | 0 | 50     | Doctor not found
        BVA-10-02 | Doctor ID 1 (first ID)                 | 1 | 50     | Doctor updated successfully
        BVA-10-03 | Fee 4.99 (just below minimum 5.00)     | 1 | 4.99   | Consultation fee must be between 5.00 and 500.00
        BVA-10-04 | Fee 5.00 (minimum)                     | 1 | 5.00   | Doctor updated successfully
        BVA-10-05 | Fee 500.00 (maximum)                   | 1 | 500.00 | Doctor updated successfully
        BVA-10-06 | Fee 500.01 (just above maximum 500.00) | 1 | 500.01 | Consultation fee must be between 5.00 and 500.00
        """)
    void boundaryValues(String id, String condition, long doctor, String fee, String expected) {
        boundary(id, condition, input("id", doctor, "fee", fee), expected, () -> update(doctor, "fee", fee));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-10-01", "update(): the row is changed", input("id", doctorId, "fee", "75"),
                "Doctor updated successfully", () -> update(doctorId, "fee", "75"));
        assertAll("stored doctor",
                () -> assertEquals(Money.of("75"), stored().consultationFee()),
                () -> assertEquals(2, context.doctors().findAll().size()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-10-02", "update(): throw for unknown doctor", input("id", UNKNOWN_ID),
                "Doctor not found", () -> update(UNKNOWN_ID, "fee", "75"));
        statement("ST-10-03", "validate(): throw for email of another doctor",
                input("id", doctorId, "email", OTHER_EMAIL), "Doctor email is already registered",
                () -> update(doctorId, "email", OTHER_EMAIL));
        assertEquals("omar@hospital.test", stored().email(), "the stored doctor is unchanged");
    }

    @Test
    void branches() {
        branch("BR-10-01", "findById().isEmpty(): TRUE", input("id", UNKNOWN_ID), "Doctor not found",
                () -> update(UNKNOWN_ID, "name", "Omar Nasser"));
        branch("BR-10-02", "findById().isEmpty(): FALSE, emailExists(): FALSE (own email is ignored)",
                input("id", doctorId, "email", "omar@hospital.test"), "Doctor updated successfully",
                () -> update(doctorId, "email", "omar@hospital.test"));
        branch("BR-10-03", "emailExists(): TRUE", input("id", doctorId, "email", OTHER_EMAIL),
                "Doctor email is already registered", () -> update(doctorId, "email", OTHER_EMAIL));
    }
}
