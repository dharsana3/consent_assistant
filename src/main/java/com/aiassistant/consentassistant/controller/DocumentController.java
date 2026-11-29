package com.aiassistant.consentassistant.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.aiassistant.consentassistant.dto.DocumentResponse;
import com.aiassistant.consentassistant.dto.DocumentUploadResponse;
import com.aiassistant.consentassistant.dto.DocumentVersionResponse;
import com.aiassistant.consentassistant.service.DocumentService;
import com.aiassistant.consentassistant.service.DocumentUploadService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

	private final DocumentUploadService documentUploadService;
	private final DocumentService documentService;

	public DocumentController(DocumentUploadService documentUploadService, DocumentService documentService) {
		this.documentUploadService = documentUploadService;
		this.documentService = documentService;
	}

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<DocumentUploadResponse> uploadDocument(@RequestParam String documentName,
			@RequestParam MultipartFile file) throws IOException {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		DocumentUploadResponse response = documentUploadService.uploadDocument(email, documentName, file);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/patient")
	public ResponseEntity<List<DocumentResponse>> getPatientDocuments() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		List<DocumentResponse> documents = documentService.getPatientDocuments(email);
		return ResponseEntity.ok(documents);
	}

	@GetMapping("/{documentId}/versions")
	public ResponseEntity<List<DocumentVersionResponse>> getDocumentVersions(@PathVariable Long documentId) {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		List<DocumentVersionResponse> versions = documentService.getDocumentVersions(documentId, email);
		return ResponseEntity.ok(versions);
	}
}
