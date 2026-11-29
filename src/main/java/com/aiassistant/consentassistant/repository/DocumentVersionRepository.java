package com.aiassistant.consentassistant.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aiassistant.consentassistant.entity.DocumentStatus;
import com.aiassistant.consentassistant.entity.DocumentVersion;

public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, Long>{
	List<DocumentVersion> findByDocument_DocumentIdOrderByVersionNumberDesc(Long documentId);
	Optional<DocumentVersion>findFirstByDocument_DocumentIdOrderByVersionNumberDesc(Long documentId);
	Optional<DocumentVersion> findByDocument_DocumentIdAndIsCurrentTrue(Long documentId);
    Optional<DocumentVersion> findByDocument_DocumentIdAndVersionNumber(Long documentId, Integer versionNumber);
    boolean existsByDocument_DocumentIdAndVersionNumber(Long documentId, Integer versionNumber);
    List<DocumentVersion> findByDocument_DocumentIdAndStatus(Long documentId, DocumentStatus status);
}