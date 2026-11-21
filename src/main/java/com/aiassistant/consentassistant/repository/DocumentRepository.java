package com.aiassistant.consentassistant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aiassistant.consentassistant.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long>{
	List<Document> findByPatient_PatientId(Long patientId);
	Optional<Document> findByDocumentIdAndPatient_PatientId(Long documentId, Long patientId);
    boolean existsByDocumentIdAndPatient_PatientId(Long documentId, Long patientId);
}