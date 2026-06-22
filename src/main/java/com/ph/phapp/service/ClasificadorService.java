package com.ph.phapp.service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ph.phapp.util.GeminiResponseParser;

@Service
public class ClasificadorService {

    private static final Logger log = LoggerFactory.getLogger(ClasificadorService.class);
    private static final String PROMPT_TEMPLATE = "Eres un clasificador de intenciones para un sistema de administración de propiedad horizontal.\n\n"
            + "Clasifica el mensaje en UNA de las siguientes categorías:\n"
            + "- PAGO\n"
            + "- PQRS\n"
            + "- SERVICIOS_PUBLICOS\n"
            + "- FACTURAS\n"
            + "- OTRO\n\n"
            + "Reglas:\n"
            + "- PAGO: confirmación de pago o envío de comprobante\n"
            + "- PQRS: solicitudes, preguntas, quejas o requerimientos\n"
            + "- SERVICIOS_PUBLICOS: facturas de servicios públicos\n"
            + "- FACTURAS: cobros de proveedores o terceros\n"
            + "- OTRO: si no es claro\n\n"
            + "Responde SOLO en JSON válido:\n\n"
            + "{\n"
            + "  \"intencion\": \"CATEGORIA\",\n"
            + "  \"confianza\": 0.0\n"
            + "}\n\n"
            + "Mensaje:\n\"%s\"\n\n"
            + "Reglas adicionales:\n"
            + "- No escribir texto fuera del JSON\n"
            + "- No inventar categorías\n"
            + "- Si no estás seguro, usar OTRO";

    private static final Pattern JSON_BLOQUE_PATTERN = Pattern.compile("\\{(?:[^\\}\\\\]|\\\\.)*\\}", Pattern.DOTALL);
    private static final List<String> CATEGORIAS_VALIDAS = List.of("PAGO", "PQRS", "SERVICIOS_PUBLICOS", "FACTURAS", "OTRO");
    private static final long MAX_BLOQUE_SIZE = 10000;

    public record ResultadoClasificacionInterno(
        ClasificacionDTO resultado,
        String fallbackReason
    ) {}

    private final GeminiApiService geminiApiService;
    private final ObjectMapper objectMapper;
    private final String geminiApiKey;
    private final String geminiApiUrl;
    private final String geminiModel;

    public ClasificadorService(
            GeminiApiService geminiApiService,
            ObjectMapper objectMapper,
            @Value("${gemini.api.key}") String geminiApiKey,
            @Value("${gemini.model.flash}") String geminiModel,
            @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1/models}") String geminiApiUrl) {
        this.geminiApiService = geminiApiService;
        this.objectMapper = objectMapper;
        this.geminiApiKey = geminiApiKey;
        this.geminiApiUrl = geminiApiUrl;
        this.geminiModel = geminiModel;
    }

    public ClasificacionDTO clasificar(String mensaje) {
        ResultadoClasificacionInterno resultado = clasificarConRazon(mensaje);
        return resultado.resultado;
    }

    public ResultadoClasificacionInterno clasificarConRazon(String mensaje) {
        try {
            String prompt = String.format(PROMPT_TEMPLATE, mensaje.replace("\"", "\\\""));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String uri = String.format("%s/%s:generateContent?key=%s", geminiApiUrl, geminiModel, geminiApiKey);

            Map<String, Object> body = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of("temperature", 0.0)
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            String respuesta;

            try {
                respuesta = geminiApiService.postGenerateContent(uri, request);
            } catch (RestClientException e) {
                log.warn("Error HTTP al llamar Gemini: {}", e.getMessage());
                ClasificacionDTO local = clasificacionLocal(mensaje);
                return new ResultadoClasificacionInterno(
                        local,
                        "http_error_local_fallback"
                );
            }

            if (respuesta == null || respuesta.isBlank()) {
                return new ResultadoClasificacionInterno(
                        new ClasificacionDTO("OTRO", 0.0),
                        "sin_json_en_respuesta"
                );
            }

            String jsonRespuesta = extraerJsonDesdeRespuesta(respuesta);
            if (jsonRespuesta == null) {
                return new ResultadoClasificacionInterno(
                        new ClasificacionDTO("OTRO", 0.0),
                        "sin_json_en_respuesta"
                );
            }

            JsonNode nodo;
            try {
                nodo = objectMapper.readTree(jsonRespuesta);
            } catch (Exception e) {
                log.warn("JSON invalido extraido: {}", e.getMessage());
                return new ResultadoClasificacionInterno(
                        new ClasificacionDTO("OTRO", 0.0),
                        "json_invalido"
                );
            }

            String intencion = nodo.path("intencion").asText(null);
            double confianza = normalizarConfianza(nodo.get("confianza"));

            if (!esIntencionValida(intencion)) {
                return new ResultadoClasificacionInterno(
                        new ClasificacionDTO("OTRO", 0.0),
                        "intencion_invalida"
                );
            }

            if (!esConfianzaValida(confianza)) {
                return new ResultadoClasificacionInterno(
                        new ClasificacionDTO("OTRO", 0.0),
                        "confianza_invalida"
                );
            }

            return new ResultadoClasificacionInterno(
                    new ClasificacionDTO(intencion, confianza),
                    "success"
            );

        } catch (Exception e) {
            log.warn("Error inesperado clasificando mensaje via Gemini: {}", e.getMessage());
            ClasificacionDTO local = clasificacionLocal(mensaje);
            return new ResultadoClasificacionInterno(
                    local,
                    "http_error_local_fallback"
            );
        }
    }

    /**
     * Fallback determinístico para no perder correos cuando Gemini no responde.
     */
    private ClasificacionDTO clasificacionLocal(String mensaje) {
        if (mensaje == null || mensaje.isBlank()) {
            return new ClasificacionDTO("OTRO", 0.35);
        }
        String t = mensaje.toLowerCase();

        if (contieneAlguno(t, "pago", "pague", "pagué", "comprobante", "transferencia", "consignacion", "consignación")) {
            return new ClasificacionDTO("PAGO", 0.55);
        }
        if (contieneAlguno(t, "pqrs", "queja", "reclamo", "peticion", "petición", "solicitud", "humedad", "fuga", "ruido", "administracion", "administración")) {
            return new ClasificacionDTO("PQRS", 0.60);
        }
        if (contieneAlguno(t, "servicio publico", "servicios publicos", "acueducto", "energia", "energía", "gas")) {
            return new ClasificacionDTO("SERVICIOS_PUBLICOS", 0.55);
        }
        if (contieneAlguno(t, "factura proveedor", "cuenta de cobro", "proveedor", "nit")) {
            return new ClasificacionDTO("FACTURAS", 0.55);
        }
        return new ClasificacionDTO("OTRO", 0.35);
    }

    private boolean contieneAlguno(String texto, String... patrones) {
        for (String p : patrones) {
            if (texto.contains(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gemini a veces devuelve 0.95 y otras veces 95; normalizamos a 0..1
     */
    private double normalizarConfianza(JsonNode nodoConfianza) {
        if (nodoConfianza == null || nodoConfianza.isNull()) {
            return -1;
        }
        double v = nodoConfianza.asDouble(-1);
        if (v > 1.0 && v <= 100.0) {
            return v / 100.0;
        }
        return v;
    }

    private String extraerJsonDesdeRespuesta(String respuesta) {
        if (respuesta == null || respuesta.isBlank()) {
            return null;
        }

        String textoModelo = GeminiResponseParser.extractModelText(respuesta);
        if (textoModelo != null) {
            String t = textoModelo.trim();
            if (esJsonValido(t)) {
                return t;
            }
            for (String bloque : extraerBloquesJson(textoModelo)) {
                if (esJsonValido(bloque)) {
                    return bloque.trim();
                }
            }
        }

        try {
            JsonNode root = objectMapper.readTree(respuesta);

            JsonNode candidate = root.path("output").path(0).path("content").path(0).path("text");
            if (candidate.isTextual() && esJsonValido(candidate.asText())) {
                return candidate.asText().trim();
            }

            candidate = root.path("output_text");
            if (candidate.isTextual() && esJsonValido(candidate.asText())) {
                return candidate.asText().trim();
            }

            candidate = root.path("content");
            if (candidate.isTextual() && esJsonValido(candidate.asText())) {
                return candidate.asText().trim();
            }
        } catch (Exception e) {
            log.debug("No se pudo procesar JSON directo: {}", e.getMessage());
        }

        for (String bloque : extraerBloquesJson(respuesta)) {
            if (esJsonValido(bloque)) {
                return bloque.trim();
            }
        }

        return null;
    }

    private List<String> extraerBloquesJson(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }

        Matcher matcher = JSON_BLOQUE_PATTERN.matcher(texto);
        List<String> bloques = new java.util.ArrayList<>();

        while (matcher.find()) {
            String bloque = matcher.group();
            // Limitar tamaño de bloques analizados
            if (bloque.length() <= MAX_BLOQUE_SIZE) {
                bloques.add(bloque);
            }
        }

        return bloques;
    }

    private boolean esJsonValido(String texto) {
        try {
            objectMapper.readTree(texto.trim());
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private boolean esIntencionValida(String intencion) {
        if (intencion == null) {
            return false;
        }
        String normalized = intencion.trim().toUpperCase();
        return CATEGORIAS_VALIDAS.contains(normalized);
    }

    private boolean esConfianzaValida(double confianza) {
        return confianza >= 0.0 && confianza <= 1.0;
    }

    // TODO FUTURO:
    // - Contar porcentaje de fallback
    // - Medir distribución de intenciones
    // - Detectar baja confianza (<0.5)
}

