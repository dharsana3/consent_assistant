
package com.aiassistant.consentassistant.dto;

import java.time.LocalDateTime;

import com.aiassistant.consentassistant.entity.DocumentStatus;

public record DocumentUploadResponse(
        Long documentId,
        Long versionId,
        Integer versionNumber,
        DocumentStatus status,
        LocalDateTime uploadedAt
) {
}
