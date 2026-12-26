package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.model.User;
import com.se430.hms.support.RequirementTest;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Requirement 2: User Login")
class Req02UserLoginTest extends RequirementTest {

    private static final String EMAIL = "alice@uni.edu";
    private static final String PASSWORD = "Secure@123";
    private static final String WRONG_PASSWORD = "Wrong@123";

    Req02UserLoginTest() {
        super(2);
    }

    @BeforeEach
    void registerAlice() {
        context.auth().register("Alice Smith", EMAIL, PASSWORD, PASSWORD);
    }

    private String login(String email, String password) {
        return context.auth().login(email, password).message();
    }

    private void failLogins(int times) {
        for (int i = 0; i < times; i++) {
            outcomeOf(() -> login(EMAIL, WRONG_PASSWORD));
        }
    }

    private User alice() {
        return context.users().findByEmail(EMAIL).orElseThrow();
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        EP-02-01 | Valid: registered email and correct password | alice@uni.edu | Secure@123 | Login successful
        EP-02-02 | Valid: email in different letter case        | ALICE@UNI.EDU | Secure@123 | Login successful
        EP-02-03 | Invalid: email is not registered             | bob@uni.edu   | Secure@123 | Invalid email or password
        EP-02-04 | Invalid: password is wrong                   | alice@uni.edu | Wrong@123  | Invalid email or password
        EP-02-05 | Invalid: password in different letter case   | alice@uni.edu | secure@123 | Invalid email or password
        EP-02-06 | Invalid: email is empty                      | ''            | Secure@123 | Email is required
        EP-02-07 | Invalid: password is empty                   | alice@uni.edu | ''         | Password is required
        """)
    void equivalencePartitions(String id, String condition, String email, String password, String expected) {
        partition(id, condition, input("email", email, "password", password), expected,
                () -> login(email, password));
    }

    @Test
    void equivalencePartitionForLockedAccount() {
        failLogins(5);
        partition("EP-02-08", "Invalid: account is locked",
                input("email", EMAIL, "password", PASSWORD), "Account is locked. Try again later",
                () -> login(EMAIL, PASSWORD));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-02-01 | Correct login after 4 failed attempts (just below limit 5) | 4 | 0   | Login successful
        BVA-02-02 | Correct login after 5 failed attempts (limit)              | 5 | 0   | Account is locked. Try again later
        BVA-02-03 | 899 seconds after locking (just below 15 minutes)          | 5 | 899 | Account is locked. Try again later
        BVA-02-04 | 900 seconds after locking (exactly 15 minutes)             | 5 | 900 | Login successful
        """)
    void boundaryValuesOfLocking(String id, String condition, int failedAttempts, int secondsLater,
                                 String expected) {
        failLogins(failedAttempts);
        clock.advance(Duration.ofSeconds(secondsLater));

        boundary(id, condition, input("failed attempts", failedAttempts, "seconds later", secondsLater,
                "password", PASSWORD), expected, () -> login(EMAIL, PASSWORD));
    }

    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource(delimiter = '|', textBlock = """
        BVA-02-05 | Email length 0 (just below minimum 1)    | ''            | Secure@123 | Email is required
        BVA-02-06 | Email length 1 (minimum)                 | a             | Secure@123 | Invalid email or password
        BVA-02-07 | Password length 0 (just below minimum 1) | alice@uni.edu | ''         | Password is required
        BVA-02-08 | Password length 1 (minimum)              | alice@uni.edu | S          | Invalid email or password
        """)
    void boundaryValuesOfLength(String id, String condition, String email, String password, String expected) {
        boundary(id, condition, input("email", email, "password", password), expected,
                () -> login(email, password));
    }

    @Test
    void statementsOfSuccessfulPath() {
        failLogins(2);
        statement("ST-02-01", "login(): failed attempts are reset and the session starts",
                input("email", EMAIL, "password", PASSWORD), "Login successful", () -> login(EMAIL, PASSWORD));

        assertEquals(EMAIL, context.auth().currentUser().orElseThrow().email());
        assertEquals(0, alice().failedAttempts());
    }

    @Test
    void statementsForActiveSession() {
        login(EMAIL, PASSWORD);
        statement("ST-02-02", "login(): throw for active session",
                input("email", EMAIL, "password", PASSWORD), "Another user is already logged in",
                () -> login(EMAIL, PASSWORD));
    }

    @Test
    void statementsForUnknownEmail() {
        statement("ST-02-03", "login(): throw for unknown email",
                input("email", "nobody@uni.edu", "password", PASSWORD), "Invalid email or password",
                () -> login("nobody@uni.edu", PASSWORD));
    }

    @Test
    void statementsForWrongPassword() {
        statement("ST-02-04", "rejectWrongPassword(): the attempt is counted",
                input("email", EMAIL, "password", WRONG_PASSWORD), "Invalid email or password",
                () -> login(EMAIL, WRONG_PASSWORD));
        assertEquals(1, alice().failedAttempts());
        assertNull(alice().lockedUntil());
    }

    @Test
    void statementsForLocking() {
        failLogins(4);
        statement("ST-02-05", "rejectWrongPassword(): the account is locked",
                input("failed attempts", 4, "password", WRONG_PASSWORD),
                "Too many failed attempts. Account locked for 15 minutes", () -> login(EMAIL, WRONG_PASSWORD));
        assertNotNull(alice().lockedUntil());

        statement("ST-02-06", "login(): throw for locked account",
                input("email", EMAIL, "password", PASSWORD), "Account is locked. Try again later",
                () -> login(EMAIL, PASSWORD));
    }

    @Test
    void branchesOfSession() {
        branch("BR-02-01", "currentUser != null: FALSE, locked: FALSE, password matches: TRUE",
                input("email", EMAIL, "password", PASSWORD), "Login successful", () -> login(EMAIL, PASSWORD));
        branch("BR-02-02", "currentUser != null: TRUE",
                input("email", EMAIL, "password", PASSWORD), "Another user is already logged in",
                () -> login(EMAIL, PASSWORD));
    }

    @Test
    void branchesOfPasswordCheck() {
        branch("BR-02-03", "password matches: FALSE, attempts < 5: TRUE",
                input("failed attempts", 0, "password", WRONG_PASSWORD), "Invalid email or password",
                () -> login(EMAIL, WRONG_PASSWORD));
        failLogins(3);
        branch("BR-02-04", "password matches: FALSE, attempts < 5: FALSE",
                input("failed attempts", 4, "password", WRONG_PASSWORD),
                "Too many failed attempts. Account locked for 15 minutes", () -> login(EMAIL, WRONG_PASSWORD));
        assertTrue(alice().isLockedAt(NOW));
    }

    @Test
    void branchesOfLock() {
        failLogins(5);
        branch("BR-02-05", "lockedUntil != null: TRUE, now before lockedUntil: TRUE",
                input("seconds later", 0, "password", PASSWORD), "Account is locked. Try again later",
                () -> login(EMAIL, PASSWORD));
        clock.advance(Duration.ofMinutes(16));
        branch("BR-02-06", "lockedUntil != null: TRUE, now before lockedUntil: FALSE",
                input("seconds later", 960, "password", PASSWORD), "Login successful",
                () -> login(EMAIL, PASSWORD));
    }

    @Test
    void branchForUnknownEmail() {
        branch("BR-02-07", "findByEmail() is empty: TRUE",
                input("email", "nobody@uni.edu", "password", PASSWORD), "Invalid email or password",
                () -> login("nobody@uni.edu", PASSWORD));
    }
}
