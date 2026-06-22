package com.ph.phapp.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "apartamentos")
@Data
public class Apartamento {
    
    @Id
    @Column(name = "apto_id")
    private Long aptoId;
    
    @Column(nullable = false)
    private String propietario;
    
    private Double coeficiente;
    
    @Column(name = "cuota_2025")
    private Double cuota2025;
    
    @Column(name = "coeficiente_apto")
    private Double coeficienteApto;
    
    @Column(name = "deposito_num")
    private Integer depositoNum;
    
    @Column(name = "deposito_pct")
    private Double depositoPct;
    
    @Column(name = "ocupado")
    private Boolean ocupado;

    // Relaciones
    @JsonIgnore
    @OneToMany(mappedBy = "apartamento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ApartamentoCorreo> correos;
    
    @JsonIgnore
    @OneToMany(mappedBy = "apartamento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ApartamentoParqueadero> parqueaderos;
    
    @JsonIgnore
    @OneToMany(mappedBy = "apartamento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PagoAdministracion> pagos;
    
    @JsonIgnore
    @OneToMany(mappedBy = "apartamento", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PQRS> pqrs;
}
