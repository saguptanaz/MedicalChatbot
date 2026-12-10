
package com.medicalchatbot.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PrescriptionOCRService {

    public String extractText(MultipartFile image) {

        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Please upload a prescription image.");
        }

        String contentType = image.getContentType();

        if (contentType == null ||
                !(contentType.equals("image/png") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/tiff"))) {
            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG or TIFF images are allowed."
            );
        }

        Path tempFile = null;

        try {
            tempFile = Files.createTempFile("prescription_", ".png");

            image.transferTo(tempFile.toFile());

            Tesseract tesseract = new Tesseract();

            // Tesseract installation directory
            tesseract.setDatapath(
                    "C:/Program Files/Tesseract-OCR/tessdata"
            );

            // English prescription text
            tesseract.setLanguage("eng");

            String extractedText = tesseract.doOCR(tempFile.toFile());

            if (extractedText == null || extractedText.trim().isEmpty()) {
                return "No readable text found. Please upload a clearer image.";
            }

            return extractedText.trim();

        } catch (IOException | TesseractException e) {
            throw new RuntimeException(
                    "Unable to read prescription image: " + e.getMessage(), e
            );

        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                }
            }
        }
    }
}
