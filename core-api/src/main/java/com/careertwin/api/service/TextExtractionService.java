package com.careertwin.api.service;

import com.careertwin.api.exception.UnprocessableEvidenceException;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Extracts plain text from an uploaded resume/certificate file (PDF, DOCX, plain text)
 * before handing it to ai-service. career-twin-ai intentionally does not OCR scanned
 * images here — that capability is policy-twin-ai's differentiator. If a file has no
 * extractable text layer, this fails loudly rather than silently producing empty evidence.
 */
@Service
public class TextExtractionService {

    private final Tika tika = new Tika();

    public String extractText(MultipartFile file) {
        try {
            String text = tika.parseToString(file.getInputStream());
            if (text == null || text.isBlank()) {
                throw new UnprocessableEvidenceException(
                        "No extractable text found in '" + file.getOriginalFilename() + "'. "
                                + "Scanned images without a text layer are not supported here.");
            }
            return text.trim();
        } catch (IOException e) {
            throw new UnprocessableEvidenceException("Could not read uploaded file: " + e.getMessage());
        } catch (org.apache.tika.exception.TikaException e) {
            throw new UnprocessableEvidenceException("Could not parse uploaded file: " + e.getMessage());
        }
    }
}
