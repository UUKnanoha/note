package com.note.platform.modules.auth.dto;

public record TwoFactorSendResponse(
        String message,
        String devCode,
        long expiresInSeconds) {
}
