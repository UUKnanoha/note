package com.note.platform.modules.auth.domain;

import java.time.LocalDateTime;

public record RefreshTokenRecord(
        long refreshId,
        long userId,
        String tokenHash,
        LocalDateTime issuedAt,
        LocalDateTime expiresAt,
        LocalDateTime revokedAt) {

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired(LocalDateTime now) {
        return expiresAt.isBefore(now);
    }
}
