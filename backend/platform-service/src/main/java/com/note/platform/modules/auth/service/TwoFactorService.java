package com.note.platform.modules.auth.service;

import com.note.platform.modules.auth.security.OtpProperties;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TwoFactorService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<Long, OtpRecord> otpStore = new ConcurrentHashMap<>();
    private final OtpProperties otpProperties;

    public TwoFactorService(OtpProperties otpProperties) {
        this.otpProperties = otpProperties;
    }

    public OtpIssue issueOtp(long userId) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plusSeconds(otpProperties.getCodeExpireMinutes() * 60L);
        otpStore.put(userId, new OtpRecord(code, expiresAt));
        return new OtpIssue(code, expiresAt.getEpochSecond() - Instant.now().getEpochSecond());
    }

    public void verifyOtp(long userId, String code) {
        OtpRecord record = otpStore.get(userId);
        if (record == null || Instant.now().isAfter(record.expiresAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP has expired");
        }
        if (!record.code().equals(code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP code is invalid");
        }
        otpStore.remove(userId);
    }

    public boolean shouldReturnDevCode() {
        return otpProperties.isDevReturnCode();
    }

    public record OtpIssue(String code, long expiresInSeconds) {
    }

    private record OtpRecord(String code, Instant expiresAt) {
    }
}
