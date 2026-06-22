package com.ph.phapp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.PagoEmailLog;

@Repository
public interface PagoEmailLogRepository extends JpaRepository<PagoEmailLog, String> {
    Optional<PagoEmailLog> findByGmailMessageId(String gmailMessageId);
    
    long countByProcesado(Boolean procesado);
    
    long countByResultado(String resultado);
}
