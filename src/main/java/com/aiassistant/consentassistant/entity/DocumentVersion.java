
package com.aiassistant.consentassistant.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "document_versions",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"document_id", "version_number"}
        )
    }
)
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long versionId;

    @Column(nullable = false)
    private Integer versionNumber;

    @Column(nullable = false)
    private String filePath;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @Column(nullable = false)
    private Boolean isCurrent = false;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    protected DocumentVersion() {
    }

    public DocumentVersion(Integer versionNumber, String filePath) {
        this.versionNumber = versionNumber;
        this.filePath = filePath;
        this.status = DocumentStatus.UPLOADED;
        this.uploadedAt = LocalDateTime.now();
    }

    public Long getVersionId() {
        return versionId;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus status) {
        this.status = status;
    }

    public Boolean getIsCurrent() {
        return isCurrent;
    }

    public void setIsCurrent(Boolean isCurrent) {
        this.isCurrent = isCurrent;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public Document getDocument() {
        return document;
    }

    public void setDocument(Document document) {
        this.document = document;
    }
}
