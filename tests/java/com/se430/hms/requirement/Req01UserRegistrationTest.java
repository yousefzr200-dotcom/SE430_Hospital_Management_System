package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.model.Role;
import com.se430.hms.model.User;
import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 1: User Registration")
class Req01UserRegistrationTest extends RequirementTest {

    private static final String NAME = "Alice Smith";
    private static final String EMAIL = "alice@uni.edu";
    private static final String PASSWORD = "Secure@123";

    Req01UserRegistrationTest() {
        super(1);
    }

    private String register(String name, String email, String password, String confirmation) {
        return context.auth().register(name, email, password, confirmation).message();
    }

    private static String describe(String name, String email, String password, String confirmation) {
        return input("name", name, "email", email, "password", password, "confirm", confirmation);
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-01-01 | Valid: all fields are correct          | Alice Smith | alice@uni.edu | Secure@123 | Secure@123 | Registration successful
        EP-01-02 | Invalid: name is empty                 | ''          | alice@uni.edu | Secure@123 | Secure@123 | Full name is required
        EP-01-03 | Invalid: name contains digits          | Alice 123   | alice@uni.edu | Secure@123 | Secure@123 | Full name may contain only letters, spaces, dots, apostrophes and hyphens
        EP-01-04 | Invalid: email is empty                | Alice Smith | ''            | Secure@123 | Secure@123 | Email is required
        EP-01-05 | Invalid: email has no @                | Alice Smith | alice.uni.edu | Secure@123 | Secure@123 | Email format is invalid
        EP-01-06 | Invalid: password has no uppercase     | Alice Smith | alice@uni.edu | secure@123 | secure@123 | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        EP-01-07 | Invalid: password has no lowercase     | Alice Smith | alice@uni.edu | SECURE@123 | SECURE@123 | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        EP-01-08 | Invalid: password has no digit         | Alice Smith | alice@uni.edu | Secure@abc | Secure@abc | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        EP-01-09 | Invalid: password has no symbol        | Alice Smith | alice@uni.edu | Secure1234 | Secure1234 | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        EP-01-10 | Invalid: confirmation is different     | Alice Smith | alice@uni.edu | Secure@123 | Secure@124 | Passwords do not match
        """)
    void equivalencePartitions(String id, String condition, String name, String email, String password,
                               String confirmation, String expected) {
        partition(id, condition, describe(name, email, password, confirmation), expected,
                () -> register(name, email, password, confirmation));
    }

    @Test
    void equivalencePartitionForUsedEmail() {
        register(NAME, EMAIL, PASSWORD, PASSWORD);

        partition("EP-01-11", "Invalid: email is already registered (different letter case)",
                describe("Bob Stone", "ALICE@uni.edu", PASSWORD, PASSWORD), "Email is already registered",
                () -> register("Bob Stone", "ALICE@uni.edu", PASSWORD, PASSWORD));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-01-01 | Name length 2 (just below minimum 3)       | name     | 2   | Full name must be between 3 and 50 characters
        BVA-01-02 | Name length 3 (minimum)                    | name     | 3   | Registration successful
        BVA-01-03 | Name length 50 (maximum)                   | name     | 50  | Registration successful
        BVA-01-04 | Name length 51 (just above maximum 50)     | name     | 51  | Full name must be between 3 and 50 characters
        BVA-01-05 | Password length 7 (just below minimum 8)   | password | 7   | Password must be between 8 and 20 characters
        BVA-01-06 | Password length 8 (minimum)                | password | 8   | Registration successful
        BVA-01-07 | Password length 20 (maximum)               | password | 20  | Registration successful
        BVA-01-08 | Password length 21 (just above maximum 20) | password | 21  | Password must be between 8 and 20 characters
        BVA-01-09 | Email length 100 (maximum)                 | email    | 100 | Registration successful
        BVA-01-10 | Email length 101 (just above maximum 100)  | email    | 101 | Email must be at most 100 characters
        """)
    void boundaryValues(String id, String condition, String field, int length, String expected) {
        String name = field.equals("name") ? letters(length) : NAME;
        String password = field.equals("password") ? "Aa1!" + letters(length - 4) : PASSWORD;
        String email = field.equals("email") ? letters(length - 9) + "@test.com" : EMAIL;

        boundary(id, condition, describe(name, email, password, password), expected,
                () -> register(name, email, password, password));
    }

    @Test
    void statementsOfSuccessfulPath() {
        statement("ST-01-01", "register(): all checks pass, the user is inserted",
                describe(NAME, EMAIL, PASSWORD, PASSWORD), "Registration successful",
                () -> register(NAME, EMAIL, PASSWORD, PASSWORD));

        User saved = context.users().findByEmail(EMAIL).orElseThrow();
        assertAll("saved account",
                () -> assertEquals(NAME, saved.fullName()),
                () -> assertEquals(Role.STAFF, saved.role()),
                () -> assertNotEquals(PASSWORD, saved.passwordHash(), "the password is stored hashed"));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        ST-01-02 | register(): throw for different passwords | Alice Smith | alice@uni.edu | Secure@123 | Other@1234 | Passwords do not match
        ST-01-03 | requiredText(): throw for missing value   | ' '         | alice@uni.edu | Secure@123 | Secure@123 | Full name is required
        ST-01-04 | text(): throw for wrong length            | Al          | alice@uni.edu | Secure@123 | Secure@123 | Full name must be between 3 and 50 characters
        ST-01-05 | personName(): throw for wrong characters  | Alice_Smith | alice@uni.edu | Secure@123 | Secure@123 | Full name may contain only letters, spaces, dots, apostrophes and hyphens
        ST-01-06 | email(): throw for wrong format           | Alice Smith | alice@uni     | Secure@123 | Secure@123 | Email format is invalid
        ST-01-07 | password(): throw for wrong length        | Alice Smith | alice@uni.edu | Se@1       | Se@1       | Password must be between 8 and 20 characters
        ST-01-08 | password(): throw for weak password       | Alice Smith | alice@uni.edu | password   | password   | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        """)
    void statementsOfFailurePaths(String id, String condition, String name, String email, String password,
                                  String confirmation, String expected) {
        statement(id, condition, describe(name, email, password, confirmation), expected,
                () -> register(name, email, password, confirmation));
        assertEquals(0, context.users().count(), "no account may be created");
    }

    @Test
    void statementsForTooLongEmail() {
        String email = letters(120) + "@test.com";
        statement("ST-01-09", "email(): throw for too long email", describe(NAME, email, PASSWORD, PASSWORD),
                "Email must be at most 100 characters", () -> register(NAME, email, PASSWORD, PASSWORD));
    }

    @Test
    void statementsForUsedEmail() {
        register(NAME, EMAIL, PASSWORD, PASSWORD);
        statement("ST-01-10", "register(): throw for registered email",
                describe(NAME, EMAIL, PASSWORD, PASSWORD), "Email is already registered",
                () -> register(NAME, EMAIL, PASSWORD, PASSWORD));
        assertEquals(1, context.users().count());
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BR-01-01 | value == null: TRUE                      |             | alice@uni.edu | Secure@123 | Secure@123 | Full name is required
        BR-01-02 | value == null: FALSE, isBlank: TRUE      | '   '       | alice@uni.edu | Secure@123 | Secure@123 | Full name is required
        BR-01-03 | length < min: TRUE                       | Al          | alice@uni.edu | Secure@123 | Secure@123 | Full name must be between 3 and 50 characters
        BR-01-04 | name pattern does not match: TRUE        | Alice#      | alice@uni.edu | Secure@123 | Secure@123 | Full name may contain only letters, spaces, dots, apostrophes and hyphens
        BR-01-05 | email pattern does not match: TRUE       | Alice Smith | @uni.edu      | Secure@123 | Secure@123 | Email format is invalid
        BR-01-06 | password length < min: TRUE              | Alice Smith | alice@uni.edu | Aa1!       | Aa1!       | Password must be between 8 and 20 characters
        BR-01-07 | password is weak: TRUE                   | Alice Smith | alice@uni.edu | secure123  | secure123  | Password must contain an uppercase letter, a lowercase letter, a digit and a symbol
        BR-01-08 | password differs from confirmation: TRUE | Alice Smith | alice@uni.edu | Secure@123 |            | Passwords do not match
        BR-01-09 | every condition above: FALSE             | Alice Smith | alice@uni.edu | Secure@123 | Secure@123 | Registration successful
        """)
    void branches(String id, String condition, String name, String email, String password,
                  String confirmation, String expected) {
        branch(id, condition, describe(name, email, password, confirmation), expected,
                () -> register(name, email, password, confirmation));
    }

    @Test
    void branchesForLongValues() {
        String longName = letters(60);
        branch("BR-01-10", "length < min: FALSE, length > max: TRUE",
                describe(longName, EMAIL, PASSWORD, PASSWORD), "Full name must be between 3 and 50 characters",
                () -> register(longName, EMAIL, PASSWORD, PASSWORD));

        String longPassword = "Aa1!" + letters(30);
        branch("BR-01-11", "password length > max: TRUE", describe(NAME, EMAIL, longPassword, longPassword),
                "Password must be between 8 and 20 characters",
                () -> register(NAME, EMAIL, longPassword, longPassword));

        String longEmail = letters(95) + "@test.com";
        branch("BR-01-12", "email length > max: TRUE", describe(NAME, longEmail, PASSWORD, PASSWORD),
                "Email must be at most 100 characters", () -> register(NAME, longEmail, PASSWORD, PASSWORD));
    }

    @Test
    void branchForUsedEmail() {
        assertFalse(context.users().findByEmail(EMAIL).isPresent());
        register(NAME, EMAIL, PASSWORD, PASSWORD);
        assertTrue(context.users().findByEmail(EMAIL).isPresent());

        branch("BR-01-13", "findByEmail().isPresent(): TRUE", describe(NAME, EMAIL, PASSWORD, PASSWORD),
                "Email is already registered", () -> register(NAME, EMAIL, PASSWORD, PASSWORD));
    }
}
