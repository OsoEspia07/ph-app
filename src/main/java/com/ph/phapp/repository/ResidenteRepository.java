package com.ph.phapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.Residente;

@Repository
public interface ResidenteRepository extends JpaRepository<Residente, Long> {
    List<Residente> findByApartamentoAptoId(Integer aptoId);
    Residente findByEmail(String email);
    List<Residente> findByActivo(Boolean activo);
}
