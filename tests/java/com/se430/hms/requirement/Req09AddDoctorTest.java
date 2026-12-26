package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.se430.hms.model.Doctor;
import com.se430.hms.support.RequirementTest;
import com.se430.hms.util.Money;
import com.se430.hms.util.NumberParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Each row changes one field of an otherwise valid doctor. */
@DisplayName("Requirement 9: Add Doctor")
class Req09AddDoctorTest extends RequirementTest {

    Req09AddDoctorTest() {
        super(9);
    }

    private String add(String field, String value) {
        return context.doctors().add(DoctorFields.with(0, savedDepartment(), field, value)).message();
    }

    /** The form sends the fee as text, so it is parsed before the doctor is built. */
    private String addWithTypedFee(String fee) {
        return add("fee", NumberParser.decimal("Consultation fee", fee).toPlainString());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-09-01 | Valid: all fields are correct          | name           | Omar Nasser       | Doctor added successfully
        EP-09-02 | Valid: fee with two decimal places     | fee            | 35.75             | Doctor added successfully
        EP-09-03 | Invalid: name is empty                 | name           | ''                | Full name is required
        EP-09-04 | Invalid: email format is wrong         | email          | omar.hospital     | Email format is invalid
        EP-09-05 | Invalid: phone has a wrong prefix      | phone          | 0551234567        | Phone number must be 10 digits starting with 07
        EP-09-06 | Invalid: no department is chosen       | department     |                   | Department is required
        EP-09-07 | Invalid: department does not exist     | department     | 999               | Department not found
        EP-09-08 | Invalid: specialization is empty       | specialization | ''                | Specialization is required
        EP-09-09 | Invalid: fee is missing                | fee            |                   | Consultation fee is required
        EP-09-10 | Invalid: fee is negative               | fee            | -20               | Consultation fee must be between 5.00 and 500.00
        EP-09-11 | Invalid: fee has three decimal places  | fee            | 35.755            | Consultation fee must have at most 2 decimal places
        """)
    void equivalencePartitions(String id, String condition, String field, String value, String expected) {
        partition(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void equivalencePartitionsForUsedEmailAndTextFee() {
        savedDoctor();
        partition("EP-09-12", "Invalid: email belongs to another doctor",
                input("email", "omar@hospital.test"), "Doctor email is already registered",
                () -> add("email", "omar@hospital.test"));
        partition("EP-09-13", "Invalid: fee is not a number", input("fee", "fifty"),
                "Consultation fee must be a number", () -> addWithTypedFee("fifty"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-09-01 | Fee 4.99 (just below minimum 5.00)     | 4.99   | Consultation fee must be between 5.00 and 500.00
        BVA-09-02 | Fee 5.00 (minimum)                     | 5.00   | Doctor added successfully
        BVA-09-03 | Fee 500.00 (maximum)                   | 500.00 | Doctor added successfully
        BVA-09-04 | Fee 500.01 (just above maximum 500.00) | 500.01 | Consultation fee must be between 5.00 and 500.00
        """)
    void boundaryFees(String id, String condition, String fee, String expected) {
        boundary(id, condition, input("fee", fee), expected, () -> addWithTypedFee(fee));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-09-05 | Name length 2 (just below minimum 3)             | name           | 2  | Full name must be between 3 and 50 characters
        BVA-09-06 | Name length 3 (minimum)                          | name           | 3  | Doctor added successfully
        BVA-09-07 | Name length 50 (maximum)                         | name           | 50 | Doctor added successfully
        BVA-09-08 | Name length 51 (just above maximum 50)           | name           | 51 | Full name must be between 3 and 50 characters
        BVA-09-09 | Specialization length 2 (just below minimum 3)   | specialization | 2  | Specialization must be between 3 and 50 characters
        BVA-09-10 | Specialization length 3 (minimum)                | specialization | 3  | Doctor added successfully
        BVA-09-11 | Specialization length 50 (maximum)               | specialization | 50 | Doctor added successfully
        BVA-09-12 | Specialization length 51 (just above maximum 50) | specialization | 51 | Specialization must be between 3 and 50 characters
        """)
    void boundaryLengths(String id, String condition, String field, int length, String expected) {
        String value = letters(length);
        boundary(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-09-01", "add(): the validated doctor is inserted", input("fee", "45.5"),
                "Doctor added successfully", () -> add("fee", "45.5"));

        Doctor saved = context.doctors().findAll().getFirst();
        assertAll("saved doctor",
                () -> assertEquals("Omar Nasser", saved.fullName()),
                () -> assertEquals("Cardiology", saved.department().name()),
                () -> assertEquals(Money.of("45.50"), saved.consultationFee()));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        ST-09-02 | requireDepartment(): throw for unknown department | department | 999   | Department not found
        ST-09-03 | amount(): throw for too many decimals             | fee        | 9.999 | Consultation fee must have at most 2 decimal places
        ST-09-04 | amount(): throw for value out of range            | fee        | 900   | Consultation fee must be between 5.00 and 500.00
        """)
    void statementsOfValidation(String id, String condition, String field, String value, String expected) {
        statement(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void statementsForUsedEmailAndTextFee() {
        savedDoctor();
        statement("ST-09-05", "validate(): throw for used email", input("email", "omar@hospital.test"),
                "Doctor email is already registered", () -> add("email", "omar@hospital.test"));
        statement("ST-09-06", "NumberParser.decimal(): catch NumberFormatException", input("fee", "4O"),
                "Consultation fee must be a number", () -> addWithTypedFee("4O"));
        assertEquals(1, context.doctors().findAll().size());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-09-01 | department == null: TRUE                       | department |                 | Department is required
        BR-09-02 | department not found: TRUE                     | department | 999             | Department not found
        BR-09-03 | decimal places > 2: TRUE                       | fee        | 10.001          | Consultation fee must have at most 2 decimal places
        BR-09-04 | fee < min: TRUE                                | fee        | 1               | Consultation fee must be between 5.00 and 500.00
        BR-09-05 | fee < min: FALSE, fee > max: TRUE              | fee        | 501             | Consultation fee must be between 5.00 and 500.00
        BR-09-06 | fee conditions: FALSE, emailExists(): FALSE    | email      | new@hospital.jo | Doctor added successfully
        """)
    void branches(String id, String condition, String field, String value, String expected) {
        branch(id, condition, input(field, value), expected, () -> add(field, value));
    }

    @Test
    void branchForUsedEmail() {
        savedDoctor();
        branch("BR-09-07", "emailExists(): TRUE", input("email", "OMAR@hospital.test"),
                "Doctor email is already registered", () -> add("email", "OMAR@hospital.test"));
    }
}
