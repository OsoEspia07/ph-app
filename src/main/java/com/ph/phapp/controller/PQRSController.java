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

import com.ph.phapp.model.PQRS;
import com.ph.phapp.repository.PQRSRepository;

@RestController
@RequestMapping("/api/pqrs")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PQRSController {
    
    @Autowired
    private PQRSRepository repo;
    
    @GetMapping
    public ResponseEntity<List<PQRS>> obtenerTodos() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<PQRS> crear(@RequestBody PQRS pqrs) {
        PQRS saved = repo.save(pqrs);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PQRS> actualizar(@PathVariable String id, @RequestBody PQRS pqrs) {
        pqrs.setCasoId(id);
        PQRS updated = repo.save(pqrs);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<PQRS>> obtenerPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(repo.findByEstado(estado));
    }
    
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<PQRS>> obtenerPorTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(repo.findByTipo(tipo));
    }
    
    @GetMapping("/apartamento/{aptoId}")
    public ResponseEntity<List<PQRS>> obtenerPorApartamento(@PathVariable Integer aptoId) {
        return ResponseEntity.ok(repo.findByApartamentoAptoId(aptoId));
    }
}
