package com.note.platform.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "username/email/phone is required")
        String username,

        @NotBlank(message = "password is required")
        String password) {
}
