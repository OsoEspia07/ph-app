package com.ph.phapp.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartBody;
import com.google.api.services.gmail.model.ModifyMessageRequest;
import com.ph.phapp.model.EmailContext;
import com.ph.phapp.util.EmailAddressUtil;

@Service
public class GmailPollingService {

    private static final Logger log = LoggerFactory.getLogger(GmailPollingService.class);
    private static final Set<String> processedIds = ConcurrentHashMap.newKeySet();

    private final Gmail gmail;
    private final AgentOrchestratorService agentOrchestratorService;
    private final Set<String> ignoredSenders;
    private final String pdfPassword;
    private final Executor emailTaskExecutor;

    public GmailPollingService(Gmail gmail,
                               AgentOrchestratorService agentOrchestratorService,
                               @Qualifier("emailTaskExecutor") Executor emailTaskExecutor,
                               @Value("${agent.ignored.senders}") String ignoredSenders,
                               @Value("${pdf.password}") String pdfPassword) {
        this.gmail = gmail;
        this.agentOrchestratorService = agentOrchestratorService;
        this.emailTaskExecutor = emailTaskExecutor;
        this.ignoredSenders = List.of(ignoredSenders.split(",")).stream()
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());
        this.pdfPassword = pdfPassword;
    }

    @Scheduled(fixedDelayString = "${agent.polling.interval}")
    public void pollEmails() {
        try {
            // Buscar TODOS los correos de los últimos 30 minutos (ventana amplia)
            // Gmail a veces tarda segundos en indexar correos nuevos
            long thirtyMinutesAgo = System.currentTimeMillis() - (30 * 60 * 1000);
            long timestampSeconds = thirtyMinutesAgo / 1000;
            String query = "in:inbox after:" + timestampSeconds;
            
            log.debug("🔍 Buscando correos (últimos 30 minutos): {} | timestamp={}", query, new java.util.Date(thirtyMinutesAgo));
            
            List<Message> messages = gmail.users().messages().list("me")
                .setQ(query)
                .setMaxResults(50L)
                .execute()
                .getMessages();
            
            if (messages == null || messages.isEmpty()) {
                log.debug("✓ Sin correos encontrados en ventana de búsqueda");
                return;
            }
            
            log.info("📧 {} correo(s) detectado(s) en inbox - procesando...", messages.size());
            
            for (Message msg : messages) {
                if (processedIds.contains(msg.getId())) {
                    log.debug("⊘ Correo ya procesado: {}", msg.getId());
                    continue;
                }

                final String messageId = msg.getId();
                log.info("🔄 Encolando correo: {}", messageId);
                emailTaskExecutor.execute(() -> processMessage(messageId));
            }
        } catch (Exception e) {
            log.error("❌ Error consultando Gmail", e);
        }
    }

    private void processMessage(String messageId) {
        // Marcar como procesado INMEDIATAMENTE (antes de cualquier operación)
        // Esto previene que se reprocese si falla algo después
        if (!processedIds.add(messageId)) {
            log.debug("⊘ Correo ya procesado (por otra thread): {}", messageId);
            return;
        }

        try {
            log.info("📨 Obteniendo detalles del correo: {}", messageId);
            Message message = gmail.users().messages().get("me", messageId).setFormat("full").execute();
            
            String fromRaw = getHeader(message, "From");
            log.debug("   From: {}", fromRaw);

            if (fromRaw != null && ignoredSenders.stream().anyMatch(fromRaw::contains)) {
                log.info("   ✗ Ignorado (sender en lista negra)");
                markAsRead(messageId);
                return;
            }

            String from = EmailAddressUtil.extractPrimaryAddress(fromRaw);
            if (from == null || from.isBlank()) {
                from = fromRaw != null ? fromRaw.trim() : "";
            }

            String subject = getHeader(message, "Subject");
            String date = getHeader(message, "Date");
            LocalDateTime receivedAt = parseDate(date);
            
            log.debug("   Subject: {}", subject);
            log.debug("   Date: {}", receivedAt);

            String body = extractPlainText(message.getPayload());
            List<EmailContext.AttachmentContent> attachments = extractAttachments(message, message.getPayload());
            
            log.debug("   Body length: {} chars, Attachments: {}", body.length(), attachments.size());

            EmailContext context = new EmailContext(messageId, subject, from, body, receivedAt, attachments);
            log.info("   ✓ Enviando a AgentOrchestratorService...");
            agentOrchestratorService.process(context);
            log.info("   ✓ Procesamiento completado exitosamente");
            
            markAsRead(messageId);

        } catch (Exception e) {
            log.error("   ❌ ERROR procesando mensaje {}: {}", messageId, e.getMessage(), e);
        }
    }

    private void markAsRead(String messageId) {
        try {
            ModifyMessageRequest mods = new ModifyMessageRequest();
            mods.setRemoveLabelIds(Collections.singletonList("UNREAD"));
            gmail.users().messages().modify("me", messageId, mods).execute();
        } catch (Exception e) {
            log.warn("No se pudo marcar como leído el mensaje {}", messageId, e);
        }
    }

    private String getHeader(Message message, String name) {
        if (message.getPayload() == null || message.getPayload().getHeaders() == null) {
            return null;
        }
        return message.getPayload().getHeaders().stream()
            .filter(h -> name.equalsIgnoreCase(h.getName()))
            .map(h -> h.getValue())
            .findFirst().orElse(null);
    }

    private LocalDateTime parseDate(String dateString) {
        if (dateString == null) {
            return LocalDateTime.now();
        }
        try {
            OffsetDateTime odt = OffsetDateTime.parse(dateString, DateTimeFormatter.RFC_1123_DATE_TIME);
            return odt.toLocalDateTime();
        } catch (Exception e) {
            log.warn("No se pudo parsear fecha {}, usando now", dateString);
            return LocalDateTime.now();
        }
    }

    private String extractPlainText(MessagePart part) {
        if (part == null) return "";
        if ("text/plain".equalsIgnoreCase(part.getMimeType())
                && part.getBody() != null
                && part.getBody().getData() != null) {
            return decodeBase64(part.getBody().getData());
        }
        if (part.getParts() == null) return "";
        return part.getParts().stream()
                .map(this::extractPlainText)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private List<EmailContext.AttachmentContent> extractAttachments(Message message, MessagePart part) {
        if (part == null) return Collections.emptyList();

        List<EmailContext.AttachmentContent> list = new ArrayList<>();

        if (part.getParts() != null) {
            for (MessagePart child : part.getParts()) {
                list.addAll(extractAttachments(message, child));
            }
        }

        if (part.getFilename() != null && !part.getFilename().isBlank()
                && part.getBody() != null && part.getBody().getAttachmentId() != null) {
            try {
                MessagePartBody attachPart = gmail.users().messages().attachments()
                        .get("me", message.getId(), part.getBody().getAttachmentId())
                        .execute();
                byte[] data = Base64.getUrlDecoder().decode(attachPart.getData());
                String mimeType = part.getMimeType();
                String extractedText;

                if (mimeType != null && mimeType.contains("pdf")) {
                    extractedText = extractTextFromPdf(data);
                } else if (mimeType != null && mimeType.startsWith("image/")) {
                    extractedText = "[IMAGEN]";
                } else {
                    extractedText = new String(data, StandardCharsets.UTF_8);
                }

                list.add(new EmailContext.AttachmentContent(part.getFilename(), mimeType, extractedText));
            } catch (Exception e) {
                log.error("Error extrayendo attachment {}", part.getFilename(), e);
            }
        }

        return list;
    }

    private String extractTextFromPdf(byte[] data) {
        try (PDDocument document = Loader.loadPDF(data, pdfPassword)) {
            return new PDFTextStripper().getText(document);
        } catch (Exception ex) {
            log.warn("No se pudo leer PDF con contraseña, reintentando sin contraseña", ex);
            try (PDDocument document = Loader.loadPDF(data)) {
                return new PDFTextStripper().getText(document);
            } catch (Exception ex2) {
                log.warn("Falló lectura PDF sin contraseña", ex2);
                return "[PDF ilegible]";
            }
        }
    }

    private String decodeBase64(String data) {
        byte[] decoded = Base64.getUrlDecoder().decode(data);
        return new String(decoded, StandardCharsets.UTF_8);
    }

    /**
     * Procesa un correo específico por ID (útil para webhooks)
     * Llamar cuando se recibe notificación de nuevo correo
     */
    public void processNewEmail(String messageId) {
        if (processedIds.contains(messageId)) {
            log.debug("Correo ya procesado: {}", messageId);
            return;
        }
        try {
            log.info("🔔 WEBHOOK: Procesando correo nuevo: {}", messageId);
            processMessage(messageId);
        } catch (Exception e) {
            log.error("❌ Error en webhook al procesar: {}", messageId, e);
        }
    }
}
