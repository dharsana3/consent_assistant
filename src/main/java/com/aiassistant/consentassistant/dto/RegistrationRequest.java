
package com.aiassistant.consentassistant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank String name,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8, message = "Password must contain at least 8 characters")
        String password
) {}
