package com.ph.phapp.service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.ph.phapp.model.EmailContext;
import com.ph.phapp.model.PQRS;
import com.ph.phapp.repository.ApartamentoCorreoRepository;
import com.ph.phapp.repository.ApartamentoRepository;
import com.ph.phapp.repository.PQRSRepository;
import com.ph.phapp.util.EmailAddressUtil;
import com.ph.phapp.util.GeminiResponseParser;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service
public class PqrsService {

    private static final Logger log = LoggerFactory.getLogger(PqrsService.class);

    private static final String PROMPT_TEMPLATE = 
            "Eres un asistente que analiza correos de propiedad horizontal.\n\n" +
            "Extrae la siguiente información en formato JSON válido:\n\n" +
            "{\n" +
            "  \"tipo\": \"PETICION | QUEJA | RECLAMO | SUGERENCIA\",\n" +
            "  \"descripcion\": \"resumen claro en una frase\",\n" +
            "  \"prioridad\": \"ALTA | MEDIA | BAJA\",\n" +
            "  \"categoria\": \"MANTENIMIENTO | SEGURIDAD | ADMINISTRATIVO | CONVIVENCIA | OTRO\"\n" +
            "}\n\n" +
            "Reglas:\n" +
            "- PRIORIDAD ALTA si hay riesgo, daños, fugas, seguridad o urgencias\n" +
            "- QUEJA: inconformidad\n" +
            "- RECLAMO: exige solución\n" +
            "- PETICION: solicitud\n" +
            "- SUGERENCIA: propuesta\n\n" +
            "Responder SOLO JSON válido, sin texto adicional.\n\n" +
            "Mensaje:\n%s";

    private static final Pattern JSON_PATTERN = Pattern.compile("\\{(?:[^\\}\\\\]|\\\\.)*\\}", Pattern.DOTALL);

    private final GeminiApiService geminiApiService;
    private final ObjectMapper objectMapper;
    private final String geminiApiKey;
    private final String geminiModelFlash;
    private final String cuentaEnvio;
    private final Gmail gmail;
    private final PQRSRepository pqrsRepository;
    private final ApartamentoCorreoRepository apartamentoCorreoRepository;
    private final ApartamentoRepository apartamentoRepository;

    public record PqrsExtraido(
        String tipo,
        String descripcion,
        String prioridad,
        String categoria,
        boolean conFallback
    ) {}

    public PqrsService(
            GeminiApiService geminiApiService,
            ObjectMapper objectMapper,
            @Value("${gemini.api.key}") String geminiApiKey,
            @Value("${gemini.model.flash}") String geminiModelFlash,
            @Value("${gmail.account:catolicojuanjose@gmail.com}") String cuentaEnvio,
            Gmail gmail,
            PQRSRepository pqrsRepository,
            ApartamentoCorreoRepository apartamentoCorreoRepository,
            ApartamentoRepository apartamentoRepository) {
        this.geminiApiService = geminiApiService;
        this.objectMapper = objectMapper;
        this.geminiApiKey = geminiApiKey;
        this.geminiModelFlash = geminiModelFlash;
        this.cuentaEnvio = cuentaEnvio;
        this.gmail = gmail;
        this.pqrsRepository = pqrsRepository;
        this.apartamentoCorreoRepository = apartamentoCorreoRepository;
        this.apartamentoRepository = apartamentoRepository;
    }

    /**
     * Analiza un mensaje con IA y extrae datos estructurados
     */
    public PqrsExtraido analizarConIA(String mensaje) {
        try {
            log.info("PQRS_ANALIZANDO_IA → mensaje_length={}", mensaje != null ? mensaje.length() : 0);

            String prompt = String.format(PROMPT_TEMPLATE, mensaje);
            String respuesta = llamarGemini(prompt);
            
            return parsearRespuesta(respuesta);

        } catch (Exception e) {
            log.error("ERROR_ANALIZAR_PQRS_IA → {}", e.getMessage(), e);
            return fallbackPqrs(true);
        }
    }

    /**
     * Llama a la API de Gemini con el prompt
     */
    private String llamarGemini(String prompt) throws Exception {
        try {
            String url = String.format(
                    "https://generativelanguage.googleapis.com/v1/models/%s:generateContent?key=%s",
                    geminiModelFlash, geminiApiKey);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String body = String.format(
                    "{\"contents\":[{\"parts\":[{\"text\":\"%s\"}]}],\"generationConfig\":{\"temperature\":0.0}}",
                    escape(prompt));

            HttpEntity<String> request = new HttpEntity<>(body, headers);
            String response = geminiApiService.postGenerateContent(url, request);

            log.debug("GEMINI_RESPONSE_PQRS → length={}", response != null ? response.length() : 0);
            return response;

        } catch (Exception e) {
            log.error("ERROR_GEMINI_PQRS → {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Parsea la respuesta de Gemini extrayendo JSON
     */
    private PqrsExtraido parsearRespuesta(String respuesta) {
        try {
            String textoModelo = GeminiResponseParser.extractModelText(respuesta);
            String fuente = textoModelo != null ? textoModelo : respuesta;
            Matcher matcher = JSON_PATTERN.matcher(fuente);
            if (!matcher.find()) {
                log.warn("PQRS_NO_JSON_ENCONTRADO → fallback");
                return fallbackPqrs(true);
            }

            String jsonStr = matcher.group();
            JsonNode json = objectMapper.readTree(jsonStr);

            String tipo = json.get("tipo").asText("OTRO").toUpperCase();
            String descripcion = json.get("descripcion").asText("Sin descripción");
            String prioridad = json.get("prioridad").asText("MEDIA").toUpperCase();
            String categoria = json.get("categoria").asText("OTRO").toUpperCase();

            // Validación de enums
            if (!tipo.matches("PETICION|QUEJA|RECLAMO|SUGERENCIA")) {
                tipo = "OTRO";
            }
            if (!prioridad.matches("ALTA|MEDIA|BAJA")) {
                prioridad = "MEDIA";
            }
            if (!categoria.matches("MANTENIMIENTO|SEGURIDAD|ADMINISTRATIVO|CONVIVENCIA|OTRO")) {
                categoria = "OTRO";
            }

            log.info("PQRS_ANALIZADO → tipo={}, prioridad={}, categoria={}", tipo, prioridad, categoria);
            return new PqrsExtraido(tipo, descripcion, prioridad, categoria, false);

        } catch (Exception e) {
            log.warn("ERROR_PARSEAR_PQRS → {}, fallback", e.getMessage());
            return fallbackPqrs(true);
        }
    }

    /**
     * Fallback seguro
     */
    private PqrsExtraido fallbackPqrs(boolean conFallback) {
        return new PqrsExtraido("OTRO", "Solicitud genérica", "MEDIA", "OTRO", conFallback);
    }

    /**
     * Guarda un PQRS en la base de datos.
     * Usa referencia JPA al apartamento (no {@code new Apartamento()} con solo id), para no disparar INSERT ni violar NOT NULL.
     */
    public void guardar(PqrsExtraido pqrs, EmailContext context) {
        String casoId = "PQRS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Bogota"));

        String correo = EmailAddressUtil.extractPrimaryAddress(context.from());
        Optional<Long> aptoIdOpt = correo != null
                ? apartamentoCorreoRepository.findAptoIdByCorreo(correo).map(Integer::longValue)
                : Optional.empty();

        PQRS nuevoPqrs = PQRS.builder()
                .casoId(casoId)
                .tipo(pqrs.tipo())
                .descripcion(pqrs.descripcion())
                .prioridad(pqrs.prioridad())
                .categoria(pqrs.categoria())
                .estado("PENDIENTE")
                .fechaCreacion(ahora)
                .emailRemitente(correo != null ? correo : context.from())
                .build();

        if (aptoIdOpt.isPresent()) {
            nuevoPqrs.setApartamento(apartamentoRepository.getReferenceById(aptoIdOpt.get()));
        }

        pqrsRepository.save(nuevoPqrs);
        log.info("PQRS_GUARDADO → casoId={}, tipo={}, prioridad={}, categoria={}, email={}",
                casoId, pqrs.tipo(), pqrs.prioridad(), pqrs.categoria(), correo != null ? correo : context.from());
    }

    /**
     * Responde automáticamente al usuario
     */
    public void responderUsuario(EmailContext context, PqrsExtraido pqrs) {
        try {
            String destino = EmailAddressUtil.extractPrimaryAddress(context.from());
            if (destino == null || destino.isBlank()) {
                log.warn("NO_RESPUESTA_PQRS: remitente vacío");
                return;
            }

            String asunto = "Re: " + (context.subject() != null ? context.subject() : "Su solicitud");
            String cuerpo = construirCuerpoRespuesta(pqrs);

            enviarCorreoGmail(destino, asunto, cuerpo);
            log.info("RESPUESTA_PQRS_ENVIADA → to={}, tipo={}", destino, pqrs.tipo());

        } catch (Exception e) {
            log.error("ERROR_RESPUESTA_PQRS → {}", e.getMessage(), e);
        }
    }

    /**
     * Construye el cuerpo de la respuesta automática
     */
    private String construirCuerpoRespuesta(PqrsExtraido pqrs) {
        return String.format(
                "Hemos recibido su %s.\n\n" +
                "Categoría: %s\n" +
                "Prioridad: %s\n\n" +
                "Será gestionada por administración.\n\n" +
                "Gracias por su comunicación.",
                pqrs.tipo().toLowerCase(),
                pqrs.categoria(),
                pqrs.prioridad());
    }

    /**
     * Envía correo vía Gmail API
     */
    private void enviarCorreoGmail(String destinatario, String asunto, String cuerpo) throws Exception {
        try {
            Properties props = new Properties();
            Session session = Session.getInstance(props, null);
            MimeMessage email = new MimeMessage(session);

            email.setFrom(new InternetAddress(cuentaEnvio));
            email.addRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(destinatario));
            email.setSubject(asunto, "UTF-8");
            email.setText(cuerpo, "UTF-8");

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            email.writeTo(buffer);
            byte[] bytes = buffer.toByteArray();
            String encodedEmail = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

            Message message = new Message();
            message.setRaw(encodedEmail);

            gmail.users().messages().send("me", message).execute();
            log.debug("CORREO_PQRS_ENVIADO_GMAIL_API → to={}, subject={}", destinatario, asunto);

        } catch (Exception e) {
            log.error("ERROR_ENVIO_GMAIL_PQRS → {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Escapa caracteres especiales para JSON
     */
    private String escape(String input) {
        if (input == null) return "";
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
