package com.ph.phapp.service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.Message;
import com.ph.phapp.model.EmailContext;
import com.ph.phapp.model.PagoAdministracion;
import com.ph.phapp.model.PagoEmailLog;
import com.ph.phapp.repository.ApartamentoCorreoRepository;
import com.ph.phapp.repository.PagoAdministracionRepository;
import com.ph.phapp.repository.PagoEmailLogRepository;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@Service
public class PagosService {

    private static final Logger log = LoggerFactory.getLogger(PagosService.class);

    // Regex mejorado para monto: captura todos los posibles montos
    private static final Pattern MONTO_PATTERN = Pattern.compile("(?<!\\d)(\\$?\\s?\\d{1,3}(?:\\.\\d{3})*(?:,\\d{2})?)(?!\\d)");

    // Regex mejorado para referencia: múltiples patrones
    private static final Pattern REFERENCIA_PATTERN = Pattern.compile(
            "(REF|REFERENCIA|TRANSACCION|APROBACION|CONFIRMACION|CODIGO)[\\s:]*([A-Z0-9-]{5,30})",
            Pattern.CASE_INSENSITIVE
    );

    // Regex para fechas: DD/MM/YYYY, DD-MM-YYYY, YYYY-MM-DD
    private static final Pattern FECHA_PATTERN = Pattern.compile("(\\d{2}[-/]\\d{2}[-/]\\d{4}|\\d{4}[-/]\\d{2}[-/]\\d{2})");

    // Regex para detectar pagador
    private static final Pattern PAGADOR_PATTERN = Pattern.compile(
            "(DE:|PAGADO POR|CLIENTE|REMITENTE|PROPIETARIO)[\\s:]*([A-Z][A-Za-z\\s]{3,40}?)(?:\\n|\\.|,|$)",
            Pattern.CASE_INSENSITIVE
    );

    // Palabras clave para buscar montos más relevantes
    private static final List<String> KEYWORDS_MONTO = List.of(
            "PAGO", "TRANSFERENCIA", "VALOR", "TOTAL", "MONTO", "CANTIDAD",
            "DEBE", "DEUDA", "CUOTA", "FACTURA", "COMPROBANTE", "RECIBO"
    );

    // Palabras clave para buscar fechas relevantes
    private static final List<String> KEYWORDS_FECHA = List.of(
            "PAGO", "TRANSFERENCIA", "FECHA", "REALIZADO", "EFECTUADO", "COMPROBANTE"
    );

    // Monto mínimo aceptable (ruido típico en caracteres)
    private static final BigDecimal MONTO_MINIMO = new BigDecimal("10000");

    private final Gmail gmail;
    private final String contabilidadEmail;
    private final String cuentaEnvio;
    private final PagoAdministracionRepository pagoAdminRepository;
    private final ApartamentoCorreoRepository apartamentoCorreoRepository;
    private final PagoEmailLogRepository pagoEmailLogRepository;

    public PagosService(Gmail gmail,
            @Value("${pagos.contabilidad.email:catolicojuanjose@gmail.com}") String contabilidadEmail,
            @Value("${gmail.account:catolicojuanjose@gmail.com}") String cuentaEnvio,
            PagoAdministracionRepository pagoAdminRepository,
            ApartamentoCorreoRepository apartamentoCorreoRepository,
            PagoEmailLogRepository pagoEmailLogRepository) {
        this.gmail = gmail;
        this.contabilidadEmail = contabilidadEmail;
        this.cuentaEnvio = cuentaEnvio;
        this.pagoAdminRepository = pagoAdminRepository;
        this.apartamentoCorreoRepository = apartamentoCorreoRepository;
        this.pagoEmailLogRepository = pagoEmailLogRepository;
    }

    /**
     * Clase interna para estructurar datos extraídos
     */
    private static class PagoExtraido {
        BigDecimal monto;
        String referencia;
        LocalDate fecha;
        String pagador;
        List<BigDecimal> montosDetectados;
        List<LocalDate> fechasDetectadas;
        String nivelConfianza; // ALTA, MEDIA, BAJA
        int cantidadMontos;

        boolean esCompleto() {
            return monto != null;
        }

        boolean montoValido() {
            return monto != null && monto.compareTo(MONTO_MINIMO) >= 0;
        }

        boolean fechaValida() {
            if (fecha == null) return false;
            return !fecha.isAfter(LocalDate.now());
        }
    }

    public void procesarPago(EmailContext context) {
        try {
            log.info("INICIO_PROCESAMIENTO_PAGO → id={}, from={}, subject={}", 
                    context.gmailMessageId(), context.from(), context.subject());

            // 1. VERIFICAR DUPLICADO: Evitar reprocesar el mismo correo
            if (yaExisteEnPagoEmailLog(context.gmailMessageId())) {
                log.debug("CORREO_YA_PROCESADO → id={}, skipping procesamiento", context.gmailMessageId());
                guardarLogPago(context, null, "IGNORADO", "Correo ya procesado previamente");
                return;
            }

            // 2. Normalizar texto
            String textoNormalizado = normalizarTexto(
                    (context.subject() != null ? context.subject() : "") + " " +
                    (context.body() != null ? context.body() : "") + " " +
                    (context.allAttachmentsText() != null ? context.allAttachmentsText() : "")
            );

            // 3. Extraer datos estructurados
            PagoExtraido pagoExtraido = extraerDatos(textoNormalizado);

            // 4. Normalizar referencia (TRIM + UPPERCASE)
            if (pagoExtraido.referencia != null) {
                pagoExtraido.referencia = pagoExtraido.referencia.trim().toUpperCase();
            }

            // 5. Registrar con logs estructurados
            registrarPago(context, pagoExtraido);

            // 6. VALIDACIÓN AUTOMÁTICA contra BD
            String resultadoValidacion = "PENDIENTE_REVISION";
            if (pagoExtraido.esCompleto() && pagoExtraido.montoValido()) {
                validarPagoContraBD(context, pagoExtraido);
                resultadoValidacion = "VALIDADO_AUTOMATICO";
            }

            // 7. Guardar log de auditoría con resultado
            guardarLogPago(context, pagoExtraido, resultadoValidacion, null);

            // 8. Reenviar a contabilidad si está completo
            if (pagoExtraido.esCompleto()) {
                reenviarCorreo(context);
            }

            // 9. Responder al usuario según completitud
            responderUsuario(context.from(), context.subject(), pagoExtraido.esCompleto());

            log.info("FIN_PROCESAMIENTO_PAGO_EXITOSO → id={}, from={}, completo={}, confianza={}, resultado={}", 
                    context.gmailMessageId(), context.from(), pagoExtraido.esCompleto(), pagoExtraido.nivelConfianza, resultadoValidacion);

        } catch (Exception e) {
            log.error("ERROR_PROCESAMIENTO_PAGO → id={}, from={}, error={}", 
                    context.gmailMessageId(), context.from(), e.getMessage(), e);
            guardarLogPago(context, null, "ERROR", e.getMessage());
        }
    }

    /**
     * Valida automáticamente el pago contra la base de datos
     * Busca el apartamento por email y luego intenta encontrar un match de pago
     * Incluye: normalización, tolerancia ±5000, validación por mes, múltiples coincidencias
     */
    private void validarPagoContraBD(EmailContext context, PagoExtraido pagoExtraido) {
        try {
            // PROTECCIÓN: Validar monto crítico
            if (pagoExtraido.monto == null) {
                log.debug("VALIDACION_PAGO → monto es NULL, skipping validación");
                return;
            }

            // 1. NORMALIZAR CORREO: trim + lowercase
            String correo = context.from();
            if (correo == null || correo.isBlank()) {
                log.debug("VALIDACION_PAGO → correo vacío, skipping");
                return;
            }
            correo = correo.trim().toLowerCase();
            log.debug("VALIDACION_PAGO → correo normalizado: {}", correo);

            // 2. Buscar apartamento por email
            var aptoIdOpt = apartamentoCorreoRepository.findAptoIdByCorreo(correo);
            if (aptoIdOpt.isEmpty()) {
                log.debug("VALIDACION_PAGO → apartamento no encontrado para correo={}", correo);
                return;
            }

            Integer aptoId = aptoIdOpt.get();
            log.debug("VALIDACION_PAGO → apartamento encontrado: apto_id={}", aptoId);

            // 3. Buscar pagos pendientes
            var pagosPendientes = pagoAdminRepository.findPagosPendientes(aptoId);
            if (pagosPendientes.isEmpty()) {
                log.debug("VALIDACION_PAGO → no hay pagos pendientes para apto_id={}", aptoId);
                return;
            }

            log.debug("VALIDACION_PAGO → pagos pendientes encontrados: count={}, apto_id={}", 
                    pagosPendientes.size(), aptoId);

            Double montoDouble = pagoExtraido.monto.doubleValue();
            final double TOLERANCIA = 5000.0;

            // 4. BUSCAR MATCH: primero exacto, luego por tolerancia
            List<PagoAdministracion> candidatos = new ArrayList<>();
            
            // Match exacto
            var pagoMatchExacto = pagoAdminRepository.findByApartamentoAptoIdAndMontoCop(aptoId, montoDouble);
            if (pagoMatchExacto.isPresent()) {
                candidatos.add(pagoMatchExacto.get());
            }

            // Si no hay exacto, buscar con tolerancia ±5000
            if (candidatos.isEmpty()) {
                candidatos = pagosPendientes.stream()
                    .filter(p -> p.getMontoCop() != null)
                    .filter(p -> Math.abs(p.getMontoCop() - montoDouble) <= TOLERANCIA)
                    .toList();
                
                if (!candidatos.isEmpty()) {
                    log.debug("VALIDACION_PAGO → MATCH POR TOLERANCIA: candidatos={}, apto_id={}, monto={}", 
                            candidatos.size(), aptoId, montoDouble);
                }
            }

            if (candidatos.isEmpty()) {
                log.debug("VALIDACION_PAGO → no coincide monto (exacto ni con tolerancia ±5000): apto_id={}, monto_buscado={}", 
                        aptoId, montoDouble);
                return;
            }

            // 5. CONTROL DE MÚLTIPLES COINCIDENCIAS
            if (candidatos.size() > 1) {
                log.warn("VALIDACION_PAGO → MÚLTIPLES CANDIDATOS ENCONTRADOS: count={}, apto_id={}, monto={}", 
                        candidatos.size(), aptoId, montoDouble);
                log.warn("VALIDACION_PAGO → PENDIENTE_REVISION: requiere validación manual de {} pagos", candidatos.size());
                return;
            }

            // 6. VALIDACIÓN POR PERÍODO (mes)
            PagoAdministracion pagoMatch = candidatos.get(0);
            if (pagoExtraido.fecha != null && pagoMatch.getFecha() != null) {
                YearMonth mesFecha = YearMonth.from(pagoExtraido.fecha);
                YearMonth mesPagoBD = YearMonth.from(pagoMatch.getFecha());
                
                if (!mesFecha.equals(mesPagoBD)) {
                    log.debug("VALIDACION_PAGO → MESES NO COINCIDEN: detectada={}, bd={}, apto_id={}", 
                            mesFecha, mesPagoBD, aptoId);
                    return;
                }
                log.debug("VALIDACION_PAGO → mes coincide: {}", mesFecha);
            }

            // 7. MATCH VÁLIDO: Actualizar estado
            log.info("VALIDACION_PAGO → MATCH VÁLIDO ENCONTRADO: apto_id={}, pago_id={}, monto={}, estado_anterior={}", 
                    aptoId, pagoMatch.getPagoId(), pagoMatch.getMontoCop(), pagoMatch.getEstado());

            marcarComoValidado(pagoMatch, pagoExtraido.fecha);

            log.info("PAGO_VALIDADO_AUTOMATICAMENTE → apto_id={}, pago_id={}, monto={}, metodo=AUTO_EMAIL, confianza={}", 
                    aptoId, pagoMatch.getPagoId(), montoDouble, pagoExtraido.nivelConfianza);

        } catch (Exception e) {
            log.warn("ERROR_VALIDACION_PAGO_BD → {}", e.getMessage());
            // No interrumpir el flujo normal
        }
    }

    /**
     * Marca un pago como validado en la base de datos
     * Validación final: solo actualiza si el monto es válido y el estado es correcto
     */
    private void marcarComoValidado(PagoAdministracion pago, LocalDate fecha) {
        try {
            // VALIDACIÓN FINAL: verificar que el pago tenga estado y monto válido
            if (pago.getMontoCop() == null || pago.getMontoCop() < MONTO_MINIMO.doubleValue()) {
                log.warn("VALIDACION_FINAL_FALLIDA → pago_id={}, montoInvalido={}", 
                        pago.getPagoId(), pago.getMontoCop());
                return;
            }

            if (pago.getEstado() == null || 
                !(pago.getEstado().equals("PENDIENTE") || pago.getEstado().equals("PENDIENTE_REVISION"))) {
                log.warn("VALIDACION_FINAL_FALLIDA → pago_id={}, estadoNoValido={}", 
                        pago.getPagoId(), pago.getEstado());
                return;
            }

            // Usar timestamp de Bogotá
            LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Bogota"));
            
            pago.setEstado("VALIDADO");
            pago.setMetodo("AUTO_EMAIL");
            if (fecha != null) {
                pago.setFecha(fecha);
            }
            
            pagoAdminRepository.save(pago);
            log.info("PAGO_ACTUALIZADO_BD → pago_id={}, estado=VALIDADO, metodo=AUTO_EMAIL, timestamp={}", 
                    pago.getPagoId(), ahora);
        } catch (Exception e) {
            log.warn("ERROR_ACTUALIZAR_PAGO_BD → {}", e.getMessage());
            // No interrumpir el flujo
        }
    }

    /**
     * Normaliza el texto: mayúsculas, saltos únicos, caracteres extraños
     */
    private String normalizarTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return "";
        }

        return texto
                .toUpperCase()                          // Mayúsculas
                .replaceAll("\\r\\n", "\n")             // Normalizar saltos de línea
                .replaceAll("\n{2,}", "\n")             // Reemplazar saltos múltiples por uno
                .replaceAll("[^A-Z0-9\\s.,:/\\-$()]", ""); // Eliminar caracteres extraños
    }

    /**
     * Extrae datos estructurados del texto normalizado
     */
    private PagoExtraido extraerDatos(String textoNormalizado) {
        PagoExtraido pago = new PagoExtraido();
        pago.montosDetectados = new ArrayList<>();
        pago.fechasDetectadas = new ArrayList<>();

        // Extraer montos
        extraerMontos(textoNormalizado, pago);

        // Extraer fechas
        extraerFechas(textoNormalizado, pago);

        // Extraer referencia
        pago.referencia = extraerReferencia(textoNormalizado);

        // Extraer pagador
        pago.pagador = extraerPagador(textoNormalizado);

        // Determinar nivel de confianza
        determinarConfianza(pago);

        return pago;
    }

    /**
     * Extrae todos los montos y selecciona el más probable (el más grande, >= MONTO_MINIMO)
     */
    private void extraerMontos(String texto, PagoExtraido pago) {
        Matcher matcher = MONTO_PATTERN.matcher(texto);
        pago.cantidadMontos = 0;

        while (matcher.find()) {
            try {
                String montoStr = matcher.group(1)
                        .replace("$", "")
                        .replaceAll("\\s", "")
                        .replace(".", "")  // Quitar puntos de miles
                        .replace(",", "."); // Coma → punto decimal

                BigDecimal bdMonto = new BigDecimal(montoStr);

                if (bdMonto.compareTo(MONTO_MINIMO) >= 0) {
                    pago.montosDetectados.add(bdMonto);
                    pago.cantidadMontos++;
                }
            } catch (NumberFormatException e) {
                log.debug("Monto inválido: {}", matcher.group(1));
            }
        }

        // Seleccionar el monto mayor
        if (!pago.montosDetectados.isEmpty()) {
            pago.monto = pago.montosDetectados.stream()
                    .max(BigDecimal::compareTo)
                    .orElse(null);

            log.debug("MONTOS_DETECTADOS → cantidad={}, elegido={}, todos={}",
                    pago.cantidadMontos, pago.monto, pago.montosDetectados);
        }
    }

    /**
     * Extrae todas las fechas y selecciona la más cercana a palabras clave
     */
    private void extraerFechas(String texto, PagoExtraido pago) {
        Matcher matcher = FECHA_PATTERN.matcher(texto);

        while (matcher.find()) {
            try {
                LocalDate fecha = parsearFecha(matcher.group(1));
                if (fecha != null && !fecha.isAfter(LocalDate.now())) {
                    pago.fechasDetectadas.add(fecha);
                }
            } catch (Exception e) {
                log.debug("Fecha inválida: {}", matcher.group(1));
            }
        }

        // Seleccionar la fecha más probable (la más cercana a hoy que sea válida)
        if (!pago.fechasDetectadas.isEmpty()) {
            pago.fecha = pago.fechasDetectadas.stream()
                    .min((f1, f2) -> Long.compare(
                            java.time.temporal.ChronoUnit.DAYS.between(f1, LocalDate.now()),
                            java.time.temporal.ChronoUnit.DAYS.between(f2, LocalDate.now())
                    ))
                    .orElse(null);

            log.debug("FECHAS_DETECTADAS → cantidad={}, elegida={}, todas={}",
                    pago.fechasDetectadas.size(), pago.fecha, pago.fechasDetectadas);
        }
    }

    /**
     * Parsea una fecha en múltiples formatos
     */
    private LocalDate parsearFecha(String fechaStr) {
        DateTimeFormatter[] formatos = {
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("yyyy/MM/dd")
        };

        for (DateTimeFormatter formatter : formatos) {
            try {
                return LocalDate.parse(fechaStr, formatter);
            } catch (DateTimeParseException e) {
                // Intentar siguiente formato
            }
        }

        return null;
    }

    /**
     * Extrae la referencia (código de transacción, aprobación, etc.)
     */
    private String extraerReferencia(String texto) {
        Matcher matcher = REFERENCIA_PATTERN.matcher(texto);

        if (matcher.find()) {
            String ref = matcher.group(2).trim();
            log.debug("REFERENCIA_EXTRAIDA → {}", ref);
            return ref;
        }

        return null;
    }

    /**
     * Extrae el nombre del pagador
     */
    private String extraerPagador(String texto) {
        Matcher matcher = PAGADOR_PATTERN.matcher(texto);

        if (matcher.find()) {
            String pagador = matcher.group(2).trim();
            log.debug("PAGADOR_EXTRAIDO → {}", pagador);
            return pagador;
        }

        return null;
    }

    /**
     * Determina el nivel de confianza de la extracción
     */
    private void determinarConfianza(PagoExtraido pago) {
        if (pago.monto != null && pago.fecha != null && pago.referencia != null) {
            pago.nivelConfianza = "ALTA";
        } else if (pago.monto != null && pago.fecha != null) {
            pago.nivelConfianza = "MEDIA";
        } else if (pago.monto != null) {
            pago.nivelConfianza = "BAJA";
        } else {
            pago.nivelConfianza = "BAJA";
        }
    }

    /**
     * Trunca texto a máximo de caracteres (para auditoría)
     */
    private String truncarTexto(String texto, int maxChars) {
        if (texto == null) {
            return null;
        }
        if (texto.length() <= maxChars) {
            return texto;
        }
        return texto.substring(0, maxChars) + "... [TRUNCADO]";
    }

    /**
     * Registra el pago extraído con logging estructurado
     */
    private void registrarPago(EmailContext context, PagoExtraido pago) {
        log.info("PAGO_EXTRAIDO → "
                + "id={}, from={}, subject={}, "
                + "monto={}, fecha={}, referencia={}, pagador={}, "
                + "completo={}, confianza={}, "
                + "montos_detectados={}, fechas_detectadas={}, "
                + "monto_valido={}, fecha_valida={}",
                context.gmailMessageId(),
                context.from(),
                context.subject(),
                pago.monto != null ? pago.monto : "NO_ENCONTRADO",
                pago.fecha != null ? pago.fecha : "NO_ENCONTRADA",
                pago.referencia != null ? pago.referencia : "NO_ENCONTRADA",
                pago.pagador != null ? pago.pagador : "NO_ENCONTRADO",
                pago.esCompleto(),
                pago.nivelConfianza,
                pago.cantidadMontos,
                pago.fechasDetectadas.size(),
                pago.montoValido(),
                pago.fechaValida()
        );

        // TODO FUTURO:
        // - Persistir en base de datos (tabla pago_registro)
        // - Entidad: id (UUID), gmailMessageId, remitente, monto, referencia, fecha, pagador, 
        //           estado (PENDIENTE_VALIDACION, VALIDO, RECHAZADO), confianza, timestamp
        // - Validar monto contra deuda de residente
        // - Actualizar estado de apartamento/residente
    }

    /**
     * Reenvía el correo a contabilidad
     */
    public void reenviarCorreo(EmailContext context) {
        try {
            if (context.from() == null || context.from().isBlank()) {
                log.warn("NO_REENVIO: remitente vacío");
                return;
            }

            String asuntoReenvio = "[REENVIO_AUTOMÁTICO] " + (context.subject() != null ? context.subject() : "Pago");
            String cuerpoReenvio = construirCuerpoReenvio(context);

            enviarCorreoGmail(contabilidadEmail, asuntoReenvio, cuerpoReenvio);

            log.info("CORREO_REENVIADO_CONTABILIDAD → to={}, messageId={}", 
                    contabilidadEmail, context.gmailMessageId());

        } catch (Exception e) {
            log.error("ERROR_REENVIO_CONTABILIDAD: {}", e.getMessage(), e);
        }
    }

    /**
     * Responde al usuario según la completitud de la extracción
     */
    public void responderUsuario(String to, String subject, boolean pagoCompleto) {
        try {
            if (to == null || to.isBlank()) {
                log.warn("NO_RESPUESTA: destinatario vacío");
                return;
            }

            String asuntoRespuesta = "Re: " + (subject != null ? subject : "Su pago");
            String cuerpoRespuesta;

            if (pagoCompleto) {
                cuerpoRespuesta = "Hemos recibido su comprobante de pago. Será validado por el área administrativa.";
            } else {
                cuerpoRespuesta = "Hemos recibido su mensaje, pero no fue posible identificar completamente el comprobante de pago. Será revisado manualmente.";
            }

            enviarCorreoGmail(to, asuntoRespuesta, cuerpoRespuesta);

            log.info("RESPUESTA_USUARIO_ENVIADA → to={}, pagoCompleto={}", to, pagoCompleto);

        } catch (Exception e) {
            log.error("ERROR_RESPUESTA_USUARIO: {}", e.getMessage(), e);
        }
    }

    /**
     * Construye el cuerpo del correo para reenvío a contabilidad
     */
    private String construirCuerpoReenvio(EmailContext context) {
        return String.format(
                "--- REENVIO AUTOMATICO DE COMPROBANTE DE PAGO ---\n\n" +
                "Remitente Original: %s\n" +
                "Asunto Original: %s\n" +
                "Fecha Recepción: %s\n\n" +
                "--- CONTENIDO ---\n%s\n\n" +
                "--- ADJUNTOS PROCESADOS ---\n%s\n",
                context.from() != null ? context.from() : "Desconocido",
                context.subject() != null ? context.subject() : "Sin asunto",
                context.receivedAt() != null ? context.receivedAt() : "Desconocida",
                context.body() != null ? context.body() : "Sin contenido",
                context.allAttachmentsText() != null ? context.allAttachmentsText() : "Sin adjuntos procesados"
        );
    }

    /**
     * Envía correo vía Gmail API con mensaje MIME
     */
    private void enviarCorreoGmail(String destinatario, String asunto, String cuerpo) throws Exception {
        try {
            // Crear mensaje MIME
            Properties props = new Properties();
            Session session = Session.getInstance(props, null);
            MimeMessage email = new MimeMessage(session);

            email.setFrom(new InternetAddress(cuentaEnvio));
            email.addRecipient(jakarta.mail.Message.RecipientType.TO, new InternetAddress(destinatario));
            email.setSubject(asunto, "UTF-8");
            email.setText(cuerpo, "UTF-8");

            // Codificar para Gmail API
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            email.writeTo(buffer);
            byte[] bytes = buffer.toByteArray();
            String encodedEmail = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

            // Crear y enviar mensaje
            Message message = new Message();
            message.setRaw(encodedEmail);

            gmail.users().messages().send("me", message).execute();

            log.debug("CORREO_ENVIADO_GMAIL_API → to={}, subject={}", destinatario, asunto);

        } catch (Exception e) {
            log.error("ERROR_ENVIO_GMAIL_API: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Verifica si el correo ya fue procesado previamente (evita duplicados)
     */
    private boolean yaExisteEnPagoEmailLog(String gmailMessageId) {
        try {
            return pagoEmailLogRepository.findByGmailMessageId(gmailMessageId).isPresent();
        } catch (Exception e) {
            log.warn("ERROR_VERIFICAR_DUPLICADO → {}", e.getMessage());
            return false; // En caso de error, permitir procesamiento
        }
    }

    /**
     * Guarda un registro de auditoría del correo procesado
     * Incluye: resultado, estado, detalles de error
     */
    private void guardarLogPago(EmailContext context, PagoExtraido pago, String resultado, String detalleError) {
        try {
            LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Bogota"));

            PagoEmailLog log = PagoEmailLog.builder()
                    .gmailMessageId(context.gmailMessageId())
                    .emailFrom(context.from())
                    .subject(context.subject())
                    .monto(pago != null && pago.monto != null ? pago.monto.toString() : null)
                    .referencia(pago != null && pago.referencia != null ? pago.referencia.trim().toUpperCase() : null)
                    .fechaPago(pago != null && pago.fecha != null ? pago.fecha.toString() : null)
                    .resultado(resultado)
                    .procesado(true)
                    .fechaProcesamiento(ahora)
                    .detalleError(detalleError)
                    .build();

            pagoEmailLogRepository.save(log);

            org.slf4j.LoggerFactory.getLogger(PagosService.class).info(
                    "LOG_PAGO_GUARDADO → id={}, from={}, resultado={}, procesado=true, timestamp={}",
                    context.gmailMessageId(), context.from(), resultado, ahora);

        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(PagosService.class).warn(
                    "ERROR_GUARDAR_LOG_PAGO → id={}, error={}",
                    context.gmailMessageId(), e.getMessage(), e);
        }
    }
}


