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

import com.ph.phapp.model.Apartamento;
import com.ph.phapp.service.ApartamentoService;

@RestController
@RequestMapping("/api/apartamentos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApartamentoController {
    
    @Autowired
    private ApartamentoService apartamentoService;
    
    /**
     * Obtener todos los apartamentos
     */
    @GetMapping
    public ResponseEntity<List<Apartamento>> obtenerTodos() {
        List<Apartamento> apartamentos = apartamentoService.obtenerTodos();
        return ResponseEntity.ok(apartamentos);
    }
    
    /**
     * Obtener apartamento por ID (número de apartamento)
     */
    @GetMapping("/{id}")
    public ResponseEntity<Apartamento> obtenerPorId(@PathVariable Long id) {
        Optional<Apartamento> apartamento = apartamentoService.obtenerPorId(id);
        return apartamento.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Buscar apartamentos por propietario
     */
    @GetMapping("/buscar/{propietario}")
    public ResponseEntity<List<Apartamento>> buscarPorPropietario(@PathVariable String propietario) {
        List<Apartamento> apartamentos = apartamentoService.obtenerPorPropietario(propietario);
        return ResponseEntity.ok(apartamentos);
    }

    /**
     * Obtener apartamentos ocupados
     */
    @GetMapping("/estado/ocupados")
    public ResponseEntity<List<Apartamento>> obtenerOcupados() {
        List<Apartamento> apartamentos = apartamentoService.obtenerTodos();
        // Filtrar solo los ocupados (los que tienen ocupado = true)
        List<Apartamento> ocupados = apartamentos.stream()
            .filter(a -> a.getOcupado() != null && a.getOcupado())
            .toList();
        return ResponseEntity.ok(ocupados);
    }

    /**
     * Obtener apartamentos disponibles
     */
    @GetMapping("/estado/disponibles")
    public ResponseEntity<List<Apartamento>> obtenerDisponibles() {
        List<Apartamento> apartamentos = apartamentoService.obtenerTodos();
        // Filtrar solo los disponibles (los que tienen ocupado = false)
        List<Apartamento> disponibles = apartamentos.stream()
            .filter(a -> a.getOcupado() == null || !a.getOcupado())
            .toList();
        return ResponseEntity.ok(disponibles);
    }

    /**
     * Crear un nuevo apartamento
     */
    @PostMapping
    public ResponseEntity<Apartamento> crear(@RequestBody Apartamento apartamento) {
        Apartamento saved = apartamentoService.guardar(apartamento);
        return ResponseEntity.ok(saved);
    }

    /**
     * Actualizar un apartamento existente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Apartamento> actualizar(@PathVariable Long id, @RequestBody Apartamento apartamento) {
        apartamento.setAptoId(id);
        Apartamento updated = apartamentoService.guardar(apartamento);
        return ResponseEntity.ok(updated);
    }

    /**
     * Eliminar un apartamento
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        apartamentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
