package com.ph.phapp.repository;

import com.ph.phapp.model.Cuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CuotaRepository extends JpaRepository<Cuota, Long> {
    List<Cuota> findByApartamentoAptoIdAndEstado(Integer aptoId, String estado);
    List<Cuota> findByEstado(String estado);
    List<Cuota> findByApartamentoAptoId(Integer aptoId);
}