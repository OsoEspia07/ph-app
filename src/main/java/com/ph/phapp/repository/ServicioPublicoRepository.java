package com.ph.phapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.ServicioPublico;

@Repository
public interface ServicioPublicoRepository extends JpaRepository<ServicioPublico, String> {
    List<ServicioPublico> findByEstado(String estado);
    List<ServicioPublico> findByTipoServicio(String tipoServicio);
}
