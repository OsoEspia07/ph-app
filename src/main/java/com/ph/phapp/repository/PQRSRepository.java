package com.ph.phapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.PQRS;

@Repository
public interface PQRSRepository extends JpaRepository<PQRS, String> {
    List<PQRS> findByEstado(String estado);
    List<PQRS> findByTipo(String tipo);
    List<PQRS> findByApartamentoAptoId(Integer aptoId);
}
