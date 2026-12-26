package com.se430.hms.repository;

import com.se430.hms.database.Database;
import com.se430.hms.database.SqlTypes;
import com.se430.hms.model.Role;
import com.se430.hms.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserRepository {

    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    public User insert(String fullName, String email, String passwordHash, Role role) {
        long id = database.insert(
                "INSERT INTO users (full_name, email, password_hash, role) VALUES (?, ?, ?, ?)",
                fullName, email, passwordHash, role);
        return new User(id, fullName, email, passwordHash, role, 0, null);
    }

    public Optional<User> findByEmail(String email) {
        return database.queryOne("SELECT * FROM users WHERE email = ?", UserRepository::map, email);
    }

    public void updateLoginState(long id, int failedAttempts, LocalDateTime lockedUntil) {
        database.update("UPDATE users SET failed_attempts = ?, locked_until = ? WHERE id = ?",
                failedAttempts, lockedUntil, id);
    }

    public long count() {
        return database.queryNumber("SELECT COUNT(*) FROM users");
    }

    private static User map(ResultSet row) throws SQLException {
        return new User(
                row.getLong("id"),
                row.getString("full_name"),
                row.getString("email"),
                row.getString("password_hash"),
                SqlTypes.constant(row, "role", Role.class),
                row.getInt("failed_attempts"),
                SqlTypes.dateTime(row, "locked_until"));
    }
}
