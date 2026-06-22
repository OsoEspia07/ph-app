package com.ph.phapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ph.phapp.model.EmailContext;
import com.ph.phapp.service.ClasificadorService.ResultadoClasificacionInterno;
import com.ph.phapp.service.PqrsService.PqrsExtraido;
import com.ph.phapp.service.RecibidorService.MensajeContext;

@Service
public class AgentOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(AgentOrchestratorService.class);

    private final RecibidorService recibidorService;
    private final ClasificadorService clasificadorService;
    private final PagosService pagosService;
    private final PqrsService pqrsService;

    public AgentOrchestratorService(
            RecibidorService recibidorService,
            ClasificadorService clasificadorService,
            PagosService pagosService,
            PqrsService pqrsService) {
        this.recibidorService = recibidorService;
        this.clasificadorService = clasificadorService;
        this.pagosService = pagosService;
        this.pqrsService = pqrsService;
    }

    public void process(EmailContext context) {
        // Construir mensaje e información de truncamiento
        MensajeContext mensajeCtx = recibidorService.construirMensaje(context);
        String mensaje = mensajeCtx.texto();
        boolean truncado = mensajeCtx.truncado();

        // Clasificar y obtener razón de fallback
        ResultadoClasificacionInterno resultadoInterno = clasificadorService.clasificarConRazon(mensaje);
        ClasificacionDTO resultado = resultadoInterno.resultado();
        String fallbackReason = resultadoInterno.fallbackReason();

        boolean fallback = !fallbackReason.equalsIgnoreCase("success");

        log.info(
                "Clasificación → id={}, from={}, subject={}, intencion={}, confianza={}, length={}, truncated={}, fallback={}, reason={}",
                context.gmailMessageId(),
                context.from(),
                context.subject(),
                resultado.getIntencion(),
                resultado.getConfianza(),
                mensaje != null ? mensaje.length() : 0,
                truncado,
                fallback,
                fallbackReason);

        // Enrutamiento por intención
        switch (resultado.getIntencion()) {
            case "PAGO":
                pagosService.procesarPago(context);
                break;

            case "PQRS":
                procesarPQRS(context, mensaje);
                break;

            case "SERVICIOS_PUBLICOS":
                // TODO FUTURO: Procesar factura
                break;

            case "FACTURAS":
                // TODO FUTURO: Procesar cobros de proveedores
                break;

            default:
                log.debug("Intención no manejada: {}", resultado.getIntencion());
        }
    }

    /**
     * Procesa PQRS: extrae datos con IA y guarda en BD
     */
    private void procesarPQRS(EmailContext context, String mensaje) {
        try {
            log.info("INICIANDO_PROCESAMIENTO_PQRS → id={}, from={}, subject={}",
                    context.gmailMessageId(), context.from(), context.subject());

            // Analizar con IA
            PqrsExtraido pqrsData = pqrsService.analizarConIA(mensaje);

            // Guardar en BD
            pqrsService.guardar(pqrsData, context);

            // Responder al usuario
            pqrsService.responderUsuario(context, pqrsData);

            log.info("FIN_PROCESAMIENTO_PQRS_EXITOSO → id={}, tipo={}, prioridad={}, categoria={}",
                    context.gmailMessageId(), pqrsData.tipo(), pqrsData.prioridad(), pqrsData.categoria());

        } catch (Exception e) {
            log.error("ERROR_PROCESAMIENTO_PQRS → id={}, error={}",
                    context.gmailMessageId(), e.getMessage(), e);
        }
    }
}
