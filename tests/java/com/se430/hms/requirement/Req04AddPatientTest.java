package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.model.Patient;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Each row changes one field of an otherwise valid patient. "Today" is 2027-01-10. */
@DisplayName("Requirement 4: Add Patient")
class Req04AddPatientTest extends RequirementTest {

    Req04AddPatientTest() {
        super(4);
    }

    private String add(Patient patient) {
        return context.patients().add(patient).message();
    }

    private String add(String field, String value) {
        return add(PatientFields.with(0, field, value));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-04-01 | Valid: all fields are correct            | name       | Sara Haddad | Patient added successfully
        EP-04-02 | Valid: optional address is missing       | address    |             | Patient added successfully
        EP-04-03 | Invalid: name is empty                   | name       | ''          | Full name is required
        EP-04-04 | Invalid: name contains digits            | name       | Sara 99     | Full name may contain only letters, spaces, dots, apostrophes and hyphens
        EP-04-05 | Invalid: national ID is empty            | nationalId | ''          | National ID is required
        EP-04-06 | Invalid: national ID contains letters    | nationalId | 12345ABCDE  | National ID must be exactly 10 digits
        EP-04-07 | Invalid: date of birth is missing        | birthDate  |             | Date of birth is required
        EP-04-08 | Invalid: date of birth is in the future  | birthDate  | 2030-01-01  | Date of birth cannot be in the future
        EP-04-09 | Invalid: patient is older than 120 years | birthDate  | 1850-01-01  | Patient age cannot exceed 120 years
        EP-04-10 | Invalid: gender is missing               | gender     |             | Gender is required
        EP-04-11 | Invalid: phone has a wrong prefix        | phone      | 0612345678  | Phone number must be 10 digits starting with 07
        EP-04-12 | Invalid: blood type is missing           | bloodType  |             | Blood type is required
        """)
    void equivalencePartitions(String id, String condition, String field, String value, String expected) {
        partition(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void equivalencePartitionForUsedNationalId() {
        savedPatient();
        partition("EP-04-13", "Invalid: national ID is already registered", input("nationalId", "1234567890"),
                "National ID is already registered", () -> add("nationalId", "1234567890"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-04-01 | National ID with 9 digits (just below 10)     | nationalId | 123456789   | National ID must be exactly 10 digits
        BVA-04-02 | National ID with 10 digits (exact length)     | nationalId | 1234567890  | Patient added successfully
        BVA-04-03 | National ID with 11 digits (just above 10)    | nationalId | 12345678901 | National ID must be exactly 10 digits
        BVA-04-04 | Phone with 9 digits (just below 10)           | phone      | 079123456   | Phone number must be 10 digits starting with 07
        BVA-04-05 | Phone with 10 digits (exact length)           | phone      | 0791234567  | Patient added successfully
        BVA-04-06 | Phone with 11 digits (just above 10)          | phone      | 07912345678 | Phone number must be 10 digits starting with 07
        BVA-04-07 | Born today (latest valid date)                | birthDate  | 2027-01-10  | Patient added successfully
        BVA-04-08 | Born tomorrow (just after the latest date)    | birthDate  | 2027-01-11  | Date of birth cannot be in the future
        BVA-04-09 | Exactly 120 years old (oldest valid)          | birthDate  | 1907-01-10  | Patient added successfully
        BVA-04-10 | 120 years and 1 day old (just above maximum)  | birthDate  | 1907-01-09  | Patient age cannot exceed 120 years
        """)
    void boundaryValues(String id, String condition, String field, String value, String expected) {
        boundary(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-04-11 | Name length 2 (just below minimum 3)        | name    | 2   | Full name must be between 3 and 50 characters
        BVA-04-12 | Name length 3 (minimum)                     | name    | 3   | Patient added successfully
        BVA-04-13 | Name length 50 (maximum)                    | name    | 50  | Patient added successfully
        BVA-04-14 | Name length 51 (just above maximum 50)      | name    | 51  | Full name must be between 3 and 50 characters
        BVA-04-15 | Address length 100 (maximum)                | address | 100 | Patient added successfully
        BVA-04-16 | Address length 101 (just above maximum 100) | address | 101 | Address must be at most 100 characters
        """)
    void boundaryLengths(String id, String condition, String field, int length, String expected) {
        String value = letters(length);
        boundary(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-04-01", "add(): the validated patient is inserted", input("name", "  Sara Haddad  "),
                "Patient added successfully", () -> add("name", "  Sara Haddad  "));

        Patient saved = context.patients().findAll().getFirst();
        assertTrue(saved.id() > 0);
        assertEquals(PatientFields.VALID.withId(saved.id()), saved, "surrounding spaces are removed");
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        ST-04-02 | nationalId(): throw for wrong format     | nationalId | ABC        | National ID must be exactly 10 digits
        ST-04-03 | dateOfBirth(): throw for future date     | birthDate  | 2028-02-02 | Date of birth cannot be in the future
        ST-04-04 | dateOfBirth(): throw for excessive age   | birthDate  | 1900-01-01 | Patient age cannot exceed 120 years
        ST-04-05 | required(): throw for missing value      | gender     |            | Gender is required
        ST-04-06 | phone(): throw for wrong format          | phone      | 12345      | Phone number must be 10 digits starting with 07
        ST-04-07 | optionalText(): missing value becomes "" | address    |            | Patient added successfully
        """)
    void statementsOfValidation(String id, String condition, String field, String value, String expected) {
        statement(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void statementsForLongAddressAndUsedId() {
        String address = letters(150);
        statement("ST-04-08", "optionalText(): throw for too long text", input("address", address),
                "Address must be at most 100 characters", () -> add("address", address));

        savedPatient();
        statement("ST-04-09", "validate(): throw for registered national ID",
                input("nationalId", "1234567890"), "National ID is already registered",
                () -> add("nationalId", "1234567890"));
        assertEquals(1, context.patients().findAll().size());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-04-01 | national ID does not match: TRUE                     | nationalId | 12 34567890 | National ID must be exactly 10 digits
        BR-04-02 | birth date == null: TRUE                             | birthDate  |             | Date of birth is required
        BR-04-03 | birth date after today: TRUE                         | birthDate  | 2027-12-31  | Date of birth cannot be in the future
        BR-04-04 | after today: FALSE, more than 120 years ago: TRUE    | birthDate  | 1906-12-31  | Patient age cannot exceed 120 years
        BR-04-05 | phone does not match: TRUE                           | phone      | 0812345678  | Phone number must be 10 digits starting with 07
        BR-04-06 | address == null: TRUE                                | address    |             | Patient added successfully
        BR-04-07 | address == null: FALSE, longer than 100: FALSE       | address    | Amman       | Patient added successfully
        """)
    void branches(String id, String condition, String field, String value, String expected) {
        branch(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void branchesForLongAddressAndUsedId() {
        String address = letters(101);
        branch("BR-04-08", "address longer than 100: TRUE", input("address", address),
                "Address must be at most 100 characters", () -> add("address", address));
        branch("BR-04-09", "nationalIdExists(): FALSE", input("nationalId", "1234567890"),
                "Patient added successfully", () -> add("nationalId", "1234567890"));
        branch("BR-04-10", "nationalIdExists(): TRUE", input("nationalId", "1234567890"),
                "National ID is already registered", () -> add("nationalId", "1234567890"));
    }
}
