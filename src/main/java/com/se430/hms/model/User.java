package com.se430.hms.model;

import java.time.LocalDateTime;

/** @param lockedUntil moment the account unlocks, or {@code null} when it was never locked */
public record User(long id, String fullName, String email, String passwordHash, Role role,
                   int failedAttempts, LocalDateTime lockedUntil) {

    public boolean isLockedAt(LocalDateTime moment) {
        return lockedUntil != null && moment.isBefore(lockedUntil);
    }
}
