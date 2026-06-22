package com.ph.phapp.dto;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class N8nEventRequest {

    @NotBlank
    private String tipoEvento;

    @NotBlank
    private String origen;

    @NotBlank
    private String canal;

    @NotBlank
    private String idExterno;

    private String remitenteId;

    private String remitenteNombre;

    private String email;

    private String subject;

    @NotBlank
    private String mensaje;

    private String intencion;

    private String prioridad;

    private String nombreCliente;

    private String direccion;

    private String tipoCliente;

    private String catalogoSolicitado;

    @NotNull
    private Map<String, Object> payload;
}
