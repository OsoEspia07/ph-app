package com.ph.phapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.ph.phapp.model.EmailContext;

@Service
public class RecibidorService {

    public record MensajeContext(String texto, boolean truncado) {}

    private static final Set<String> PALABRAS_CLAVE = Set.of(
            "pago", "pagó", "pagué",
            "factura", "facturación",
            "total", "monto", "valor",
            "comprobante", "recibo",
            "transferencia", "deposito",
            "confirmación", "confirmando",
            "cuota", "servicios", "consumo"
    );

    public MensajeContext construirMensaje(EmailContext ctx) {
        String subject = ctx.subject() != null ? ctx.subject().trim() : "";
        String from = ctx.from() != null ? ctx.from().trim() : "";
        String body = ctx.body() != null ? ctx.body().trim() : "";
        String attachments = ctx.allAttachmentsText() != null ? ctx.allAttachmentsText().trim() : "";

        StringBuilder sb = new StringBuilder();
        sb.append("Asunto: ").append(subject).append("\n");
        sb.append("Remitente: ").append(from).append("\n\n");
        sb.append("Contenido:\n").append(body).append("\n\n");
        sb.append("Adjuntos:\n").append(attachments).append("\n");

        String mensaje = sb.toString();
        mensaje = limpiarTexto(mensaje);

        MensajeContext contexto = limitarTamano(mensaje);
        return contexto;
    }

    private MensajeContext limitarTamano(String texto) {
        if (texto == null) {
            return new MensajeContext("", false);
        }

        final int MAXIMO = 5000;
        final int PREFIJO = 2500;
        final int SUFIJO = 1500;
        final int BLOQUE_RELEVANTE_MAX = 1000;

        if (texto.length() <= MAXIMO) {
            return new MensajeContext(texto, false);
        }

        // Detectar líneas relevantes
        String bloqueRelevante = extraerLineasRelevantes(texto, BLOQUE_RELEVANTE_MAX);

        String inicio = texto.substring(0, Math.min(PREFIJO, texto.length()));
        String fin = texto.substring(Math.max(texto.length() - SUFIJO, 0));

        StringBuilder resultado = new StringBuilder();
        resultado.append(inicio);
        resultado.append("\n...[contenido truncado]...\n");

        if (bloqueRelevante != null && !bloqueRelevante.isBlank()) {
            resultado.append("[LÍNEAS RELEVANTES]\n");
            resultado.append(bloqueRelevante);
            resultado.append("\n");
        }

        resultado.append("\n...[fin del mensaje]...\n");
        resultado.append(fin);

        return new MensajeContext(resultado.toString(), true);
    }

    private String extraerLineasRelevantes(String texto, int maxlen) {
        if (texto == null || texto.isBlank()) {
            return null;
        }

        List<String> lineasRelevantes = new ArrayList<>();
        String[] lineas = texto.split("\\n");

        for (String linea : lineas) {
            if (linea == null || linea.isBlank()) {
                continue;
            }

            String lineaLower = linea.toLowerCase();

            // Contiene números
            if (lineaLower.matches(".*\\d+.*")) {
                lineasRelevantes.add(linea);
                continue;
            }

            // Contiene palabra clave
            for (String palabra : PALABRAS_CLAVE) {
                if (lineaLower.contains(palabra)) {
                    lineasRelevantes.add(linea);
                    break;
                }
            }
        }

        if (lineasRelevantes.isEmpty()) {
            return null;
        }

        StringBuilder bloque = new StringBuilder();
        for (String linea : lineasRelevantes) {
            if (bloque.length() + linea.length() > maxlen) {
                break;
            }
            bloque.append(linea).append("\n");
        }

        return bloque.toString().trim();
    }

    private String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }

        String limpio = texto.replaceAll("\\r\\n", " ")
                              .replaceAll("\\n", " ")
                              .replaceAll("From:", "")
                              .replaceAll("De:", "")
                              .replaceAll("Enviado desde", "")
                              .replaceAll("\\s+", " ")
                              .trim();

        return limpio;
    }
}
