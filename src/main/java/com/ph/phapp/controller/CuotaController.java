package com.ph.phapp.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ph.phapp.model.Cuota;
import com.ph.phapp.service.CuotaService;

@RestController
@RequestMapping("/api/cuotas")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CuotaController {
    
    @Autowired
    private CuotaService cuotaService;
    
    /**
     * Obtener todas las cuotas
     */
    @GetMapping
    public ResponseEntity<List<Cuota>> obtenerTodas() {
        List<Cuota> cuotas = cuotaService.obtenerTodas();
        return ResponseEntity.ok(cuotas);
    }
    
    /**
     * Obtener cuota por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Cuota> obtenerPorId(@PathVariable Long id) {
        Optional<Cuota> cuota = cuotaService.obtenerPorId(id);
        return cuota.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Crear nueva cuota
     */
    @PostMapping
    public ResponseEntity<Cuota> crear(@RequestBody Cuota cuota) {
        Cuota nueva = cuotaService.crear(cuota);
        return ResponseEntity.ok(nueva);
    }
    
    /**
     * Actualizar cuota
     */
    @PutMapping("/{id}")
    public ResponseEntity<Cuota> actualizar(@PathVariable Long id, 
                                            @RequestBody Cuota cuota) {
        Cuota actualizada = cuotaService.actualizar(id, cuota);
        return ResponseEntity.ok(actualizada);
    }
    
    /**
     * Eliminar cuota
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cuotaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    

    
   @GetMapping("/apartamento/{aptoId}/pendientes")
public ResponseEntity<List<Cuota>> obtenerPendientesPorApartamento(@PathVariable Integer aptoId) {
    List<Cuota> cuotas = cuotaService.obtenerPendientesPorApartamento(aptoId);
    return ResponseEntity.ok(cuotas);
}

@GetMapping("/apartamento/{aptoId}/vencidas")
public ResponseEntity<List<Cuota>> obtenerVencidasPorApartamento(@PathVariable Integer aptoId) {
    List<Cuota> cuotas = cuotaService.obtenerVencidasPorApartamento(aptoId);
    return ResponseEntity.ok(cuotas);
}

@GetMapping("/apartamento/{aptoId}/pagadas")
public ResponseEntity<List<Cuota>> obtenerPagadasPorApartamento(@PathVariable Integer aptoId) {
    List<Cuota> cuotas = cuotaService.obtenerPagadasPorApartamento(aptoId);
    return ResponseEntity.ok(cuotas);
}
    
    /**
     * Registrar pago de una cuota
     */
    @PostMapping("/{id}/pagar")
    public ResponseEntity<Cuota> registrarPago(@PathVariable Long id) {
        Cuota cuota = cuotaService.registrarPago(id);
        if (cuota != null) {
            return ResponseEntity.ok(cuota);
        }
        return ResponseEntity.notFound().build();
    }
}
