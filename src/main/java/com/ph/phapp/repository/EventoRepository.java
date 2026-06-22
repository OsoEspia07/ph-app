package com.ph.phapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.Evento;

@Repository
public interface EventoRepository extends JpaRepository<Evento, Long> {
}
