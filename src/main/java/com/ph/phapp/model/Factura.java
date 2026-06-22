package com.ph.phapp.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "facturas")
@Data
public class Factura {
    
    @Id
    @Column(name = "fac_id")
    private String facId;
    
    @Column(nullable = false)
    private LocalDate fecha;
    
    private String proveedor;
    
    private String concepto;
    
    @Column(name = "monto_cop")
    private Double montoCop;
    
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;
    
    @Column(nullable = false)
    private String estado;
}
