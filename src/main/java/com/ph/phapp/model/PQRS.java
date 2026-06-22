package com.ph.phapp.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pqrs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PQRS {
    
    @Id
    @Column(name = "caso_id")
    private String casoId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apto_id")
    private Apartamento apartamento;
    
    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
    
    @Column(name = "tipo")
    private String tipo; // PETICION, QUEJA, RECLAMO, SUGERENCIA
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(name = "prioridad")
    private String prioridad; // ALTA, MEDIA, BAJA
    
    @Column(name = "categoria")
    private String categoria; // MANTENIMIENTO, SEGURIDAD, ADMINISTRATIVO, CONVIVENCIA, OTRO
    
    @Column(nullable = false)
    private String estado; // PENDIENTE, EN_PROCESO, RESUELTO, CERRADO
    
    @Column(name = "email_remitente")
    private String emailRemitente;
}
