package com.ph.phapp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.PagoAdministracion;

@Repository
public interface PagoAdministracionRepository extends JpaRepository<PagoAdministracion, String> {
    List<PagoAdministracion> findByEstado(String estado);
    List<PagoAdministracion> findByApartamentoAptoId(Integer aptoId);
    
    List<PagoAdministracion> findByApartamentoAptoIdAndEstado(Integer aptoId, String estado);
    
    Optional<PagoAdministracion> findByApartamentoAptoIdAndMontoCop(Integer aptoId, Double montoCop);
    
    @Query("SELECT p FROM PagoAdministracion p WHERE p.apartamento.aptoId = :aptoId AND p.estado IN ('Por Verificar', 'PENDIENTE', 'PENDING')")
    List<PagoAdministracion> findPagosPendientes(@Param("aptoId") Integer aptoId);
}
