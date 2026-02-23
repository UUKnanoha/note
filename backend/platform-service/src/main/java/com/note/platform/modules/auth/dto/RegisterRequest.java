package com.note.platform.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 100, message = "username length must be between 3 and 100")
        String username,

        @NotBlank(message = "email is required")
        @Email(message = "email format is invalid")
        String email,

        @Pattern(regexp = "^$|^[+0-9\\-]{6,32}$", message = "phone format is invalid")
        String phone,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 64, message = "password length must be between 8 and 64")
        String password) {
}
