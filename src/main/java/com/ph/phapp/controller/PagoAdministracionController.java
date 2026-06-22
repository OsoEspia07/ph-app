package com.ph.phapp.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ph.phapp.model.PagoAdministracion;
import com.ph.phapp.model.PagoEmailLog;
import com.ph.phapp.repository.PagoAdministracionRepository;
import com.ph.phapp.repository.PagoEmailLogRepository;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PagoAdministracionController {
    
    @Autowired
    private PagoAdministracionRepository repo;

    @Autowired
    private PagoEmailLogRepository pagoEmailLogRepository;
    
    @GetMapping
    public ResponseEntity<List<PagoAdministracion>> obtenerTodos() {
        return ResponseEntity.ok(repo.findAll());
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PagoAdministracion>> obtenerPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(repo.findByEstado(estado));
    }
    
    @GetMapping("/apartamento/{aptoId}")
    public ResponseEntity<List<PagoAdministracion>> obtenerPorApartamento(@PathVariable Integer aptoId) {
        return ResponseEntity.ok(repo.findByApartamentoAptoId(aptoId));
    }

    /**
     * Obtiene todos los logs de emails de pago procesados (auditoría)
     */
    @GetMapping("/email-log")
    public ResponseEntity<List<PagoEmailLog>> obtenerLogsEmail() {
        return ResponseEntity.ok(pagoEmailLogRepository.findAll());
    }

    /**
     * Obtiene estadísticas de procesamiento de pagos por email
     */
    @GetMapping("/email-log/stats")
    public ResponseEntity<Map<String, Long>> obtenerEstadisticasEmail() {
        long procesados = pagoEmailLogRepository.countByProcesado(true);
        long validados = pagoEmailLogRepository.countByResultado("VALIDADO_AUTOMATICO");
        long pendienteRevision = pagoEmailLogRepository.countByResultado("PENDIENTE_REVISION");
        long errores = pagoEmailLogRepository.countByResultado("ERROR");
        long ignorados = pagoEmailLogRepository.countByResultado("IGNORADO");

        Map<String, Long> stats = Map.of(
                "procesados", procesados,
                "validados", validados,
                "pendienteRevision", pendienteRevision,
                "errores", errores,
                "ignorados", ignorados,
                "total", procesados
        );

        return ResponseEntity.ok(stats);
    }
}
