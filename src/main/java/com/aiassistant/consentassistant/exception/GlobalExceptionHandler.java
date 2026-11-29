
package com.aiassistant.consentassistant.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.aiassistant.consentassistant.dto.ErrorResponse;
import com.google.genai.errors.ApiException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404 - Resource not found
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException e) {

        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 400 - Invalid arguments
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException e) {

        return buildResponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 400 - DTO validation failures
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException e) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request data");

        return buildResponse(HttpStatus.BAD_REQUEST, message);
    }

    // 413 - Uploaded file exceeds configured limit
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(
            MaxUploadSizeExceededException e) {

        return buildResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "Uploaded file exceeds the allowed size limit.");
    }

    // 415 - Unsupported content type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException e) {

        return buildResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported content type. Please upload a PDF file.");
    }

    // 503 - AI service connection failure or timeout
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleResourceAccess(
            ResourceAccessException e) {

        logger.error("External service connection failure", e);

        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                "The AI service is temporarily unavailable. Please try again later.");
    }

    // Handle HTTP errors returned by external services such as Gemini
    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ErrorResponse> handleExternalServiceError(
            RestClientResponseException e) {

        int upstreamStatus = e.getStatusCode().value();

        if (upstreamStatus == 429) {
            return buildResponse(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "The AI service quota has been reached. Please try again later.");
        }

        if (upstreamStatus == 503) {
            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The AI service is temporarily unavailable. Please try again later.");
        }

        logger.error("External service returned HTTP {}", upstreamStatus, e);

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "The AI service could not process your request.");
    }

    // 500 - Unexpected application errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception e) {

        logger.error("Unexpected application error", e);

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.");
    }

    // Common response builder
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatusCode status, String message) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                HttpStatus.resolve(status.value()) != null
                        ? HttpStatus.resolve(status.value()).getReasonPhrase()
                        : "Error",
                message
        );

        return ResponseEntity.status(status).body(response);
    }
    
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleGeminiException(
            ApiException e) {

        int statusCode = e.code();

        logger.error("Gemini API error: HTTP {}", statusCode, e);

        if (statusCode == 429) {
            return buildResponse(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "The AI service quota has been reached. Please try again later."
            );
        }

        if (statusCode == 503) {
            return buildResponse(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The AI service is temporarily unavailable. Please try again later."
            );
        }

        return buildResponse(
                HttpStatus.BAD_GATEWAY,
                "The AI service could not process your request."
        );
    }
}
