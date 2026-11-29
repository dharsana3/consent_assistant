package com.aiassistant.consentassistant.dto;

import java.time.LocalDateTime;

import com.aiassistant.consentassistant.entity.DocumentStatus;

public record DocumentResponse(Long documentId,
		String documentName,
		LocalDateTime createdAt,
		Integer versionNumber,
		DocumentStatus status) {

}