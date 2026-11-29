package com.aiassistant.consentassistant.service;

import org.springframework.stereotype.Service;

import com.aiassistant.consentassistant.entity.Document;
import com.aiassistant.consentassistant.entity.Patient;
import com.aiassistant.consentassistant.repository.DocumentRepository;
import com.aiassistant.consentassistant.repository.PatientRepository;

@Service
public class DocumentOwnershipService {
	private final PatientRepository patientRepository;
	private final DocumentRepository documentRepository;
	
	public DocumentOwnershipService(PatientRepository patientRepository, DocumentRepository documentRepository)
	{
		this.patientRepository = patientRepository;
		this.documentRepository = documentRepository;
	}
	
	public Document getDocumentForPatient(Long documentId, String email)
	{
		Patient patient = patientRepository.findByEmail(email).
			orElseThrow(() -> new IllegalArgumentException("Patient doesn't exist"));
		Document document = documentRepository.findByDocumentIdAndPatient_PatientId(documentId, patient.getPatientId()).
				orElseThrow(() -> new IllegalArgumentException("Patient doesn't exist"));
		return document;
	}
}