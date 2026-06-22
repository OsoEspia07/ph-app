package com.ph.phapp.controller;

import java.util.List;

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

import com.ph.phapp.model.Factura;
import com.ph.phapp.repository.FacturaRepository;

@RestController
@RequestMapping("/api/facturas")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FacturaController {
    
    @Autowired
    private FacturaRepository repo;
    
    @GetMapping
    public ResponseEntity<List<Factura>> obtenerTodas() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<Factura> crear(@RequestBody Factura factura) {
        return ResponseEntity.ok(repo.save(factura));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Factura> actualizar(@PathVariable String id, @RequestBody Factura factura) {
        factura.setFacId(id);
        return ResponseEntity.ok(repo.save(factura));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Factura>> obtenerPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(repo.findByEstado(estado));
    }
    
    @GetMapping("/proveedor/{proveedor}")
    public ResponseEntity<List<Factura>> obtenerPorProveedor(@PathVariable String proveedor) {
        return ResponseEntity.ok(repo.findByProveedorContainingIgnoreCase(proveedor));
    }
}
