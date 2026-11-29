package com.aiassistant.consentassistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record QuestionRequest(@NotNull Long documentId, @NotNull @Positive Integer versionNumber, @NotBlank String question) {

}