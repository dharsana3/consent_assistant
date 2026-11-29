package com.aiassistant.consentassistant.service;

import java.util.List;

import org.springframework.stereotype.Service;
import java.util.Optional;
import com.aiassistant.consentassistant.entity.DocumentVersion;
import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.dto.DocumentResponse;
import com.aiassistant.consentassistant.dto.DocumentVersionResponse;
import com.aiassistant.consentassistant.entity.Document;
import com.aiassistant.consentassistant.repository.DocumentRepository;
import com.aiassistant.consentassistant.repository.DocumentVersionRepository;
import com.aiassistant.consentassistant.repository.PatientRepository;

@Service
public class DocumentService {
	private final PatientRepository patientRepository;
	private final DocumentRepository documentRepository;
	private final DocumentVersionRepository documentVersionRepository;
	private final DocumentOwnershipService documentOwnershipService;
	
	public DocumentService(PatientRepository patientRepository, DocumentRepository documentRepository, DocumentVersionRepository documentVersionRepository,
			DocumentOwnershipService documentOwnershipService)
	{
		this.patientRepository = patientRepository;
		this.documentRepository = documentRepository;
		this.documentVersionRepository = documentVersionRepository;
		this.documentOwnershipService = documentOwnershipService;
	}
	
	public List<DocumentResponse> getPatientDocuments(String email)
	{
		Patient patient = patientRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Patient Not Found!"));
		List<Document> documents = documentRepository.findByPatient_PatientId(patient.getPatientId());
		return documents.stream().map(document -> {Optional<DocumentVersion> latestVersion = documentVersionRepository.findFirstByDocument_DocumentIdOrderByVersionNumberDesc(document.getDocumentId());
		return latestVersion.map(version ->
        new DocumentResponse(
            document.getDocumentId(),
            document.getDocumentName(),
            document.getCreatedAt(),
            version.getVersionNumber(),
            version.getStatus()
        )
    ).orElse(null);}).toList();
	}
	
	public List<DocumentVersionResponse> getDocumentVersions(Long documentId, String email)
	{
		documentOwnershipService.getDocumentForPatient(documentId, email);
		List<DocumentVersion> documents = documentVersionRepository.findByDocument_DocumentIdOrderByVersionNumberDesc(documentId);
		return documents.stream().map(document -> new DocumentVersionResponse(document.getVersionId(),
				document.getVersionNumber(),
				document.getStatus(),
				document.getIsCurrent(),
				document.getUploadedAt()
				)).toList();
	}
}