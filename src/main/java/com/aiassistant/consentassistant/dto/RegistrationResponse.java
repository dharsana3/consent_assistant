
package com.aiassistant.consentassistant.dto;

public record RegistrationResponse(
        Long patientId,
        String name,
        String email,
        String message
) {}
