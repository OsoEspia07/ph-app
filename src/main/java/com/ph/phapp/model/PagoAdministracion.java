package com.ph.phapp.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "pagos_administracion")
@Data
public class PagoAdministracion {
    
    @Id
    @Column(name = "pago_id")
    private String pagoId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apto_id")
    private Apartamento apartamento;
    
    @Column(nullable = false)
    private LocalDate fecha;
    
    @Column(name = "monto_cop")
    private Double montoCop;
    
    private String metodo;
    
    @Column(nullable = false)
    private String estado;
    
    private String contabilidad;
}
