package com.ph.phapp.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "servicios_publicos")
@Data
public class ServicioPublico {
    
    @Id
    @Column(name = "sp_id")
    private String spId;
    
    @Column(nullable = false)
    private LocalDate fecha;
    
    private String empresa;
    
    @Column(name = "tipo_servicio")
    private String tipoServicio;
    
    private String periodo;
    
    @Column(name = "monto_cop")
    private Double montoCop;
    
    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;
    
    @Column(nullable = false)
    private String estado;
}
