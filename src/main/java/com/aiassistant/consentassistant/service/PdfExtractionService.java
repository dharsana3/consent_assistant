
package com.aiassistant.consentassistant.service;

import java.io.IOException;
import java.nio.file.Path;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

@Service
public class PdfExtractionService {

    public String extractText(String filePath) throws IOException {
        Path path = Path.of(filePath);
        try (PDDocument document = Loader.loadPDF(path.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String extractedText = stripper.getText(document);
            if (extractedText == null || extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "The uploaded PDF contains no extractable text");
            }
            return extractedText.trim();
        }
    }
}
