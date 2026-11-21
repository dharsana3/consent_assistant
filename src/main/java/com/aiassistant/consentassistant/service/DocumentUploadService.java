
package com.aiassistant.consentassistant.service;

import java.io.IOException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.aiassistant.consentassistant.entity.Document;
import com.aiassistant.consentassistant.entity.DocumentStatus;
import com.aiassistant.consentassistant.entity.DocumentVersion;
import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.repository.DocumentRepository;
import com.aiassistant.consentassistant.repository.DocumentVersionRepository;
import com.aiassistant.consentassistant.repository.PatientRepository;
import com.aiassistant.consentassistant.dto.DocumentUploadResponse;

@Service
public class DocumentUploadService {

    private final PatientRepository patientRepository;
    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository versionRepository;
    private final FileStorageService fileStorageService;
    private final PdfExtractionService pdfExtractionService;

    public DocumentUploadService(
            PatientRepository patientRepository,
            DocumentRepository documentRepository,
            DocumentVersionRepository versionRepository,
            FileStorageService fileStorageService,
            PdfExtractionService pdfExtractionService) {

        this.patientRepository = patientRepository;
        this.documentRepository = documentRepository;
        this.versionRepository = versionRepository;
        this.fileStorageService = fileStorageService;
        this.pdfExtractionService = pdfExtractionService;
    }

    @Transactional
    public DocumentUploadResponse uploadDocument(
            Long patientId,
            String documentName,
            MultipartFile file) throws IOException {

        // 1. Find the patient
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Patient not found"));

        // 2. Store the original PDF
        String filePath = fileStorageService.storeFile(file);

        // 3. Create and save the logical document
        Document document = new Document(documentName, patient);
        document = documentRepository.save(document);

        // 4. Create the first version
        DocumentVersion version =
                new DocumentVersion(1, filePath);

        version.setDocument(document);
        version.setStatus(DocumentStatus.PROCESSING);

        version = versionRepository.save(version);

        // 5. Extract PDF text
        try {
            String extractedText =
                    pdfExtractionService.extractText(filePath);

            // 6. Update version after successful extraction
            version.setExtractedText(extractedText);
            version.setStatus(DocumentStatus.READY);
            version.setIsCurrent(true);

        } catch (IOException | IllegalArgumentException e) {

            // Preserve the uploaded PDF and record the failure
            version.setStatus(DocumentStatus.FAILED);
            version.setIsCurrent(false);
        }

        // 7. Persist the final version state
        versionRepository.save(version);

        return new DocumentUploadResponse(
                document.getDocumentId(),
                version.getVersionId(),
                version.getVersionNumber(),
                version.getStatus(),
                version.getUploadedAt()
        );
    }
}
