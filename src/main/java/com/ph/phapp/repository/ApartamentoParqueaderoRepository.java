package com.ph.phapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.ApartamentoParqueadero;

@Repository
public interface ApartamentoParqueaderoRepository extends JpaRepository<ApartamentoParqueadero, Integer> {
    List<ApartamentoParqueadero> findByApartamentoAptoId(Integer aptoId);
}
