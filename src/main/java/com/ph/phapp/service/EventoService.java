package com.ph.phapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ph.phapp.dto.N8nEventRequest;
import com.ph.phapp.model.Evento;
import com.ph.phapp.repository.EventoRepository;

@Service
public class EventoService {

    private static final Logger log = LoggerFactory.getLogger(EventoService.class);

    private final EventoRepository eventoRepository;
    private final ObjectMapper objectMapper;

    public EventoService(EventoRepository eventoRepository, ObjectMapper objectMapper) {
        this.eventoRepository = eventoRepository;
        this.objectMapper = objectMapper;
    }

    public Evento guardarEvento(N8nEventRequest request) {
        log.info("Recibiendo evento n8n -> idExterno={}, tipoEvento={}, intencion={}",
                request.getIdExterno(), request.getTipoEvento(), request.getIntencion());

        try {
            Evento evento = Evento.builder()
                    .tipoEvento(safeTrim(request.getTipoEvento()))
                    .origen(safeTrim(request.getOrigen()))
                    .canal(safeTrim(request.getCanal()))
                    .idExterno(safeTrim(request.getIdExterno()))
                    .remitenteId(safeTrim(request.getRemitenteId()))
                    .remitenteNombre(safeTrim(request.getRemitenteNombre()))
                    .email(safeTrim(request.getEmail()))
                    .subject(safeTrim(request.getSubject()))
                    .mensaje(safeTrim(request.getMensaje()))
                    .intencion(safeTrim(request.getIntencion()))
                    .prioridad(safeTrim(request.getPrioridad()))
                    .nombreCliente(safeTrim(request.getNombreCliente()))
                    .direccion(safeTrim(request.getDireccion()))
                    .tipoCliente(safeTrim(request.getTipoCliente()))
                    .catalogoSolicitado(safeTrim(request.getCatalogoSolicitado()))
                    .payload(toJson(request))
                    .build();

            return eventoRepository.save(evento);
        } catch (Exception e) {
            log.error("Error persistiendo evento n8n -> idExterno={}, tipoEvento={}, error={}",
                    request.getIdExterno(), request.getTipoEvento(), e.getMessage(), e);
            throw e;
        }
    }

    private String toJson(N8nEventRequest request) {
        try {
            return objectMapper.writeValueAsString(
                    request.getPayload() != null ? request.getPayload() : java.util.Map.of());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("No fue posible serializar el payload del evento", e);
        }
    }

    private String safeTrim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
