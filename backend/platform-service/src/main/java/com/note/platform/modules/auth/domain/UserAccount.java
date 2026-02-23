package com.note.platform.modules.auth.domain;

import java.time.LocalDateTime;

public record UserAccount(
        long id,
        String username,
        String email,
        String phone,
        String passwordHash,
        String role,
        String status,
        int loginFailedCount,
        LocalDateTime lockedUntil,
        LocalDateTime lastFailedLoginAt,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt) {

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    public String normalizedRole() {
        return role == null ? "USER" : role.toUpperCase();
    }
}
