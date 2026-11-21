
package com.aiassistant.consentassistant.controller;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.aiassistant.consentassistant.dto.DocumentUploadResponse;
import com.aiassistant.consentassistant.service.DocumentUploadService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentUploadService documentUploadService;

    public DocumentController(
            DocumentUploadService documentUploadService) {
        this.documentUploadService = documentUploadService;
    }

    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DocumentUploadResponse> uploadDocument(
            @RequestParam Long patientId,
            @RequestParam String documentName,
            @RequestParam MultipartFile file) throws IOException {

        DocumentUploadResponse response =
                documentUploadService.uploadDocument(
                        patientId, documentName, file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
