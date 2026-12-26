package com.se430.hms.service;

import com.se430.hms.model.Role;
import com.se430.hms.model.User;
import com.se430.hms.repository.UserRepository;
import com.se430.hms.util.BusinessRuleException;
import com.se430.hms.util.PasswordHasher;
import com.se430.hms.util.ValidationException;
import com.se430.hms.util.Validator;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

/** Registration, login and logout. Holds the user of the current desktop session. */
public class AuthService {

    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final int LOCK_MINUTES = 15;

    private static final String BAD_CREDENTIALS = "Invalid email or password";

    private final UserRepository users;
    private final Clock clock;
    private User currentUser;

    public AuthService(UserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    public OperationResult<User> register(String fullName, String email, String password,
                                          String confirmation) {
        String validName = Validator.personName(fullName);
        String validEmail = Validator.email(email);
        Validator.password(password);
        if (!password.equals(confirmation)) {
            throw new ValidationException("Passwords do not match");
        }
        if (users.findByEmail(validEmail).isPresent()) {
            throw new BusinessRuleException("Email is already registered");
        }
        User user = users.insert(validName, validEmail, PasswordHasher.hash(password), Role.STAFF);
        return new OperationResult<>(user, "Registration successful");
    }

    public OperationResult<User> login(String email, String password) {
        if (currentUser != null) {
            throw new BusinessRuleException("Another user is already logged in");
        }
        String validEmail = Validator.requiredText("Email", email).toLowerCase(Locale.ROOT);
        Validator.requiredText("Password", password);
        User user = users.findByEmail(validEmail)
                .orElseThrow(() -> new BusinessRuleException(BAD_CREDENTIALS));
        if (user.isLockedAt(LocalDateTime.now(clock))) {
            throw new BusinessRuleException("Account is locked. Try again later");
        }
        if (!PasswordHasher.matches(password, user.passwordHash())) {
            throw rejectWrongPassword(user);
        }
        users.updateLoginState(user.id(), 0, null);
        currentUser = user;
        return new OperationResult<>(user, "Login successful");
    }

    public OperationResult<User> logout() {
        if (currentUser == null) {
            throw new BusinessRuleException("No user is logged in");
        }
        User loggedOut = currentUser;
        currentUser = null;
        return new OperationResult<>(loggedOut, "Logout successful");
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    private BusinessRuleException rejectWrongPassword(User user) {
        int attempts = user.failedAttempts() + 1;
        if (attempts < MAX_FAILED_ATTEMPTS) {
            users.updateLoginState(user.id(), attempts, null);
            return new BusinessRuleException(BAD_CREDENTIALS);
        }
        users.updateLoginState(user.id(), 0, LocalDateTime.now(clock).plusMinutes(LOCK_MINUTES));
        return new BusinessRuleException(
                "Too many failed attempts. Account locked for %d minutes".formatted(LOCK_MINUTES));
    }
}
