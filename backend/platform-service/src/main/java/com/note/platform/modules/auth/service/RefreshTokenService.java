package com.note.platform.modules.auth.service;

import com.note.platform.modules.auth.domain.RefreshTokenRecord;
import com.note.platform.modules.auth.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public void persistToken(long userId, String refreshToken, LocalDateTime expiresAt, String ip, String userAgent) {
        refreshTokenRepository.purgeExpired();
        refreshTokenRepository.save(userId, hashToken(refreshToken), expiresAt, ip, userAgent);
    }

    public void validateUsable(long userId, String refreshToken) {
        RefreshTokenRecord record = findRecord(refreshToken);
        if (record.userId() != userId) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token does not belong to user");
        }
        if (record.isRevoked()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has been revoked");
        }
        if (record.isExpired(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token has expired");
        }
    }

    public void rotate(String oldRefreshToken, String newRefreshToken) {
        String oldHash = hashToken(oldRefreshToken);
        String newHash = hashToken(newRefreshToken);
        refreshTokenRepository.revokeByHash(oldHash, "ROTATED", newHash);
    }

    public void revoke(String refreshToken, String reason) {
        refreshTokenRepository.revokeByHash(hashToken(refreshToken), reason, null);
    }

    public void revokeAllByUser(long userId, String reason) {
        refreshTokenRepository.revokeAllActiveByUser(userId, reason);
    }

    private RefreshTokenRecord findRecord(String refreshToken) {
        String tokenHash = hashToken(refreshToken);
        return refreshTokenRepository.findByHash(tokenHash)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token not found"));
    }

    private String hashToken(String refreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
