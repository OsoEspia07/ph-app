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

import com.ph.phapp.model.Residente;
import com.ph.phapp.service.ResidenteService;

@RestController
@RequestMapping("/api/residentes")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResidenteController {
    
    @Autowired
    private ResidenteService residenteService;
    
    /**
     * Obtener todos los residentes
     */
    @GetMapping
    public ResponseEntity<List<Residente>> obtenerTodos() {
        List<Residente> residentes = residenteService.obtenerTodos();
        return ResponseEntity.ok(residentes);
    }
    
    /**
     * Obtener residente por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Residente> obtenerPorId(@PathVariable Long id) {
        Optional<Residente> residente = residenteService.obtenerPorId(id);
        return residente.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Crear nuevo residente
     */
    @PostMapping
    public ResponseEntity<Residente> crear(@RequestBody Residente residente) {
        Residente nuevo = residenteService.crear(residente);
        return ResponseEntity.ok(nuevo);
    }
    
    /**
     * Actualizar residente
     */
    @PutMapping("/{id}")
    public ResponseEntity<Residente> actualizar(@PathVariable Long id, 
                                                 @RequestBody Residente residente) {
        Residente actualizado = residenteService.actualizar(id, residente);
        return ResponseEntity.ok(actualizado);
    }
    
    /**
     * Eliminar residente
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        residenteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Obtener residentes activos
     */
    @GetMapping("/estado/activos")
    public ResponseEntity<List<Residente>> obtenerActivos() {
        List<Residente> residentes = residenteService.obtenerActivos();
        return ResponseEntity.ok(residentes);
    }

    /**
     * Obtener residentes inactivos
     */
    @GetMapping("/estado/inactivos")
    public ResponseEntity<List<Residente>> obtenerInactivos() {
        List<Residente> residentes = residenteService.obtenerInactivos();
        return ResponseEntity.ok(residentes);
    }

    /**
     * Obtener residentes por apartamento
     */
    @GetMapping("/apartamento/{aptoId}")
    public ResponseEntity<List<Residente>> obtenerPorApartamento(@PathVariable Integer aptoId) {
        List<Residente> residentes = residenteService.obtenerPorApartamento(aptoId);
        return ResponseEntity.ok(residentes);
    }
    
    /**
     * Obtener residente por email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<Residente> obtenerPorEmail(@PathVariable String email) {
        Residente residente = residenteService.obtenerPorEmail(email);
        if (residente != null) {
            return ResponseEntity.ok(residente);
        }
        return ResponseEntity.notFound().build();
    }
}
