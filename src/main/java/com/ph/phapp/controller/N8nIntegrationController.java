package com.ph.phapp.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ph.phapp.dto.N8nEventRequest;
import com.ph.phapp.model.Evento;
import com.ph.phapp.service.EventoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/integrations/n8n")
@CrossOrigin(origins = "*", maxAge = 3600)
public class N8nIntegrationController {

    private static final Logger log = LoggerFactory.getLogger(N8nIntegrationController.class);

    private final EventoService eventoService;

    public N8nIntegrationController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, Object>> recibirEvento(@Valid @RequestBody N8nEventRequest request) {
        Evento evento = eventoService.guardarEvento(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "ok", true,
                "id", evento.getId(),
                "idExterno", evento.getIdExterno()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String field = fieldError != null ? fieldError.getField() : "request";
        String message = fieldError != null ? fieldError.getDefaultMessage() : "Request inválido";

        log.warn("Evento n8n inválido -> campo={}, error={}", field, message);

        return ResponseEntity.badRequest().body(Map.of(
                "ok", false,
                "error", "Solicitud inválida",
                "field", field,
                "message", message
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        log.error("Error controlado procesando evento n8n -> {}", ex.getMessage(), ex);
        return ResponseEntity.badRequest().body(Map.of(
                "ok", false,
                "error", ex.getMessage()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(Exception ex) {
        log.error("Error inesperado procesando evento n8n -> {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "ok", false,
                "error", "Error interno procesando el evento"
        ));
    }
}
