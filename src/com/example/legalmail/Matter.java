package com.example.legalmail;

public record Matter(String id, String clientName, boolean signedDocumentReady, int daysUntilDeadline) {
}
