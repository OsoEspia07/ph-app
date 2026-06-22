package com.ph.phapp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.ApartamentoCorreo;

@Repository
public interface ApartamentoCorreoRepository extends JpaRepository<ApartamentoCorreo, Integer> {
    List<ApartamentoCorreo> findByApartamentoAptoId(Integer aptoId);
    
    Optional<ApartamentoCorreo> findByCorreo(String correo);
    
    @Query("SELECT ac.apartamento.aptoId FROM ApartamentoCorreo ac WHERE LOWER(ac.correo) = LOWER(:correo)")
    Optional<Integer> findAptoIdByCorreo(@Param("correo") String correo);
}
