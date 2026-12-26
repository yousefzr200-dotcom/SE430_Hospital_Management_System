package com.se430.hms.requirement;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.se430.hms.support.RequirementTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Requirement 3: User Logout")
class Req03UserLogoutTest extends RequirementTest {

    private static final String EMAIL = "alice@uni.edu";
    private static final String PASSWORD = "Secure@123";

    Req03UserLogoutTest() {
        super(3);
    }

    @BeforeEach
    void registerAlice() {
        context.auth().register("Alice Smith", EMAIL, PASSWORD, PASSWORD);
    }

    private String login() {
        return context.auth().login(EMAIL, PASSWORD).message();
    }

    private String logout() {
        return context.auth().logout().message();
    }

    @Test
    void validPartition() {
        login();
        partition("EP-03-01", "Valid: a user is logged in", input("session", "Alice Smith"),
                "Logout successful", this::logout);
    }

    @Test
    void invalidPartitionWithoutLogin() {
        partition("EP-03-02", "Invalid: nobody has logged in", input("session", null),
                "No user is logged in", this::logout);
    }

    @Test
    void invalidPartitionAfterLogout() {
        login();
        logout();
        partition("EP-03-03", "Invalid: the user has already logged out", input("session", "ended"),
                "No user is logged in", this::logout);
    }

    @Test
    void invalidPartitionAfterFailedLogin() {
        outcomeOf(() -> context.auth().login(EMAIL, "Wrong@123").message());
        partition("EP-03-04", "Invalid: the login attempt failed", input("session", "failed login"),
                "No user is logged in", this::logout);
    }

    @Test
    void boundaryOfMinimumSessions() {
        boundary("BVA-03-01", "Active sessions 0 (just below minimum 1)", input("active sessions", 0),
                "No user is logged in", this::logout);
        login();
        boundary("BVA-03-02", "Active sessions 1 (minimum)", input("active sessions", 1),
                "Logout successful", this::logout);
    }

    @Test
    void boundaryOfMaximumSessions() {
        boundary("BVA-03-03", "Login that opens session 1 (maximum)", input("sessions after login", 1),
                "Login successful", this::login);
        boundary("BVA-03-04", "Login that would open session 2 (just above maximum 1)",
                input("sessions after login", 2), "Another user is already logged in", this::login);
    }

    @Test
    void statements() {
        login();
        statement("ST-03-01", "logout(): the session is cleared", input("session", "Alice Smith"),
                "Logout successful", this::logout);
        assertTrue(context.auth().currentUser().isEmpty());

        statement("ST-03-02", "logout(): throw without a session", input("session", null),
                "No user is logged in", this::logout);
    }

    @Test
    void branches() {
        branch("BR-03-01", "currentUser == null: TRUE", input("session", null),
                "No user is logged in", this::logout);
        login();
        assertFalse(context.auth().currentUser().isEmpty());
        branch("BR-03-02", "currentUser == null: FALSE", input("session", "Alice Smith"),
                "Logout successful", this::logout);
    }
}
