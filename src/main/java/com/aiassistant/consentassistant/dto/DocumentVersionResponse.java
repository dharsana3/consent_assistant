package com.aiassistant.consentassistant.dto;

import java.time.LocalDateTime;

import com.aiassistant.consentassistant.entity.DocumentStatus;

public record DocumentVersionResponse(Long versionId,
		Integer versionNumber,
		DocumentStatus status,
		Boolean isCurrent,
		LocalDateTime uploadedAt) {
}