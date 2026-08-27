package com.careertwin.api.exception;

/**
 * Raised when an evidence source can't be turned into evidence — e.g. a GitHub repo is
 * private/missing, or an uploaded file has no extractable text (career-twin-ai does not
 * perform OCR on scanned images; that is policy-twin-ai's differentiator, not this project's).
 */
public class UnprocessableEvidenceException extends RuntimeException {
    public UnprocessableEvidenceException(String message) {
        super(message);
    }
}
