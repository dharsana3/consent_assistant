package com.aiassistant.consentassistant.dto;

public record QuestionResponse(Long documentId, Integer versionNumber, String question, String answer) {
	
}