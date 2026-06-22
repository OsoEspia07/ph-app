package com.ph.phapp.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "eventos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tipo_evento", nullable = false)
    private String tipoEvento;

    @Column(nullable = false)
    private String origen;

    @Column(nullable = false)
    private String canal;

    @Column(name = "id_externo", nullable = false)
    private String idExterno;

    @Column(name = "remitente_id")
    private String remitenteId;

    @Column(name = "remitente_nombre")
    private String remitenteNombre;

    @Column
    private String email;

    @Column
    private String subject;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String mensaje;

    @Column
    private String intencion;

    @Column
    private String prioridad;

    @Column(name = "nombre_cliente")
    private String nombreCliente;

    @Column
    private String direccion;

    @Column(name = "tipo_cliente")
    private String tipoCliente;

    @Column(name = "catalogo_solicitado")
    private String catalogoSolicitado;

    @Column(columnDefinition = "jsonb", nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
