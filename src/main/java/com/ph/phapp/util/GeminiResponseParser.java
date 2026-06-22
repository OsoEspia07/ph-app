package com.ph.phapp.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Extrae el texto del modelo desde la respuesta JSON de generateContent (Gemini API v1).
 */
public final class GeminiResponseParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private GeminiResponseParser() {}

    /**
     * @return texto del primer part del primer candidate, o null si no aplica
     */
    public static String extractModelText(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            JsonNode root = MAPPER.readTree(responseBody);
            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.isEmpty()) {
                return null;
            }
            JsonNode parts = candidates.get(0).path("content").path("parts");
            if (!parts.isArray() || parts.isEmpty()) {
                return null;
            }
            String text = parts.get(0).path("text").asText(null);
            return text != null && !text.isBlank() ? text : null;
        } catch (Exception e) {
            return null;
        }
    }
}
