package com.note.platform.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record TwoFactorVerifyRequest(
        @NotBlank(message = "code is required")
        String code) {
}
