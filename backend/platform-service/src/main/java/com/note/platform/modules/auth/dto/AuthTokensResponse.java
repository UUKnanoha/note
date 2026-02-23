package com.note.platform.modules.auth.dto;

public record AuthTokensResponse(
        long userId,
        String username,
        String role,
        String accessToken,
        String refreshToken,
        long accessTokenExpiresInSeconds) {
}
