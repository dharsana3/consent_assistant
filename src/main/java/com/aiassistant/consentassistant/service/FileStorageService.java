
package com.aiassistant.consentassistant.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private final Path storageLocation;

    public FileStorageService(@Value("${app.file.upload-dir}") String uploadDir) {
        this.storageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String storeFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
        byte[] fileBytes = file.getBytes();
        if (fileBytes.length < 5 ||
                fileBytes[0] != '%' ||
                fileBytes[1] != 'P' ||
                fileBytes[2] != 'D' ||
                fileBytes[3] != 'F' ||
                fileBytes[4] != '-') {
            throw new IllegalArgumentException("Invalid PDF file");
        }
        Files.createDirectories(storageLocation);
        String uniqueFilename = UUID.randomUUID() + ".pdf";
        Path destination = storageLocation.resolve(uniqueFilename).normalize();
        if (!destination.startsWith(storageLocation)) {
            throw new SecurityException("Invalid file storage path");
        }
        Files.copy(file.getInputStream(), destination);
        return destination.toString();
    }
}
