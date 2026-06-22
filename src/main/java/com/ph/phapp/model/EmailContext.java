package com.ph.phapp.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public record EmailContext(
    String gmailMessageId,
    String subject,
    String from,
    String body,
    LocalDateTime receivedAt,
    List<AttachmentContent> attachments
) {

    public record AttachmentContent(String filename, String mimeType, String extractedText) {}

    public String allAttachmentsText() {
        return attachments.stream()
            .map(AttachmentContent::extractedText)
            .filter(text -> text != null && !text.isBlank())
            .collect(Collectors.joining("\n\n---DOCUMENTO SIGUIENTE---\n\n"));
    }
}
