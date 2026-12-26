package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Patient;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 5: Update Patient")
class Req05UpdatePatientTest extends RequirementTest {

    private static final String OTHER_NATIONAL_ID = "5555555555";

    private long patientId;

    Req05UpdatePatientTest() {
        super(5);
    }

    @BeforeEach
    void saveTwoPatients() {
        patientId = savedPatient().id();
        context.patients().add(newPatient("Omar Zaid", OTHER_NATIONAL_ID));
    }

    private String update(long id, String field, String value) {
        return context.patients().update(PatientFields.with(id, field, value)).message();
    }

    private Patient stored() {
        return context.patients().search("Haddad").getFirst();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-05-01 | Valid: new name                                | name       | Sara Haddad-Ali | Patient updated successfully
        EP-05-02 | Valid: national ID stays the same              | nationalId | 1234567890      | Patient updated successfully
        EP-05-03 | Valid: new unused national ID                  | nationalId | 7777777777      | Patient updated successfully
        EP-05-04 | Invalid: national ID belongs to someone else   | nationalId | 5555555555      | National ID is already registered
        EP-05-05 | Invalid: name is empty                         | name       | ''              | Full name is required
        EP-05-06 | Invalid: phone contains letters                | phone      | 07ABCDEFGH      | Phone number must be 10 digits starting with 07
        EP-05-07 | Invalid: date of birth is in the future        | birthDate  | 2029-01-01      | Date of birth cannot be in the future
        """)
    void equivalencePartitions(String id, String condition, String field, String value, String expected) {
        partition(id, condition, input("id", patientId, field, value), expected,
                () -> update(patientId, field, value));
    }

    @Test
    void equivalencePartitionForUnknownPatient() {
        partition("EP-05-08", "Invalid: patient does not exist", input("id", UNKNOWN_ID), "Patient not found",
                () -> update(UNKNOWN_ID, "name", "Sara Haddad"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-05-01 | Patient ID 0 (just below first ID 1)   | 0 | Patient not found
        BVA-05-02 | Patient ID 1 (first ID)                | 1 | Patient updated successfully
        """)
    void boundaryIds(String id, String condition, long patient, String expected) {
        boundary(id, condition, input("id", patient, "name", "Sara Haddad"), expected,
                () -> update(patient, "name", "Sara Haddad"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-05-03 | Name length 2 (just below minimum 3)        | name    | 2   | Full name must be between 3 and 50 characters
        BVA-05-04 | Name length 3 (minimum)                     | name    | 3   | Patient updated successfully
        BVA-05-05 | Name length 50 (maximum)                    | name    | 50  | Patient updated successfully
        BVA-05-06 | Name length 51 (just above maximum 50)      | name    | 51  | Full name must be between 3 and 50 characters
        BVA-05-07 | Address length 100 (maximum)                | address | 100 | Patient updated successfully
        BVA-05-08 | Address length 101 (just above maximum 100) | address | 101 | Address must be at most 100 characters
        """)
    void boundaryLengths(String id, String condition, String field, int length, String expected) {
        String value = letters(length);
        boundary(id, condition, input(field, value), expected, () -> update(patientId, field, value));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-05-01", "update(): the row is changed", input("id", patientId, "address", "Aqaba"),
                "Patient updated successfully", () -> update(patientId, "address", "Aqaba"));
        assertAll("stored patient",
                () -> assertEquals("Aqaba", stored().address()),
                () -> assertEquals("1234567890", stored().nationalId()),
                () -> assertEquals(2, context.patients().findAll().size()));
    }

    @Test
    void statementsOfFailurePaths() {
        statement("ST-05-02", "requirePatient(): throw for unknown patient", input("id", UNKNOWN_ID),
                "Patient not found", () -> update(UNKNOWN_ID, "address", "Aqaba"));
        statement("ST-05-03", "validate(): throw for national ID of another patient",
                input("id", patientId, "nationalId", OTHER_NATIONAL_ID), "National ID is already registered",
                () -> update(patientId, "nationalId", OTHER_NATIONAL_ID));
        assertEquals("1234567890", stored().nationalId(), "the stored patient is unchanged");
    }

    @Test
    void branches() {
        branch("BR-05-01", "findById() is empty: TRUE", input("id", UNKNOWN_ID), "Patient not found",
                () -> update(UNKNOWN_ID, "name", "Sara Haddad"));
        branch("BR-05-02", "findById() is empty: FALSE, nationalIdExists(): FALSE (own ID is ignored)",
                input("id", patientId, "nationalId", "1234567890"), "Patient updated successfully",
                () -> update(patientId, "nationalId", "1234567890"));
        branch("BR-05-03", "nationalIdExists(): TRUE",
                input("id", patientId, "nationalId", OTHER_NATIONAL_ID), "National ID is already registered",
                () -> update(patientId, "nationalId", OTHER_NATIONAL_ID));
    }
}
