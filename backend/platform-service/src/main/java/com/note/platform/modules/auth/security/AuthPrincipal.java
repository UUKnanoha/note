package com.note.platform.modules.auth.security;

public record AuthPrincipal(
        long userId,
        String username,
        String role,
        boolean twoFactorVerified) {
}
