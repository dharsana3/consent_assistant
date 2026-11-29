
package com.aiassistant.consentassistant.dto;

public record LoginResponse(
        Long patientId,
        String email,
        String token
) {}
