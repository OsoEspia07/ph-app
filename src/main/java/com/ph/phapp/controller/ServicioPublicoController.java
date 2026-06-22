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

import com.ph.phapp.model.ServicioPublico;
import com.ph.phapp.repository.ServicioPublicoRepository;

@RestController
@RequestMapping("/api/servicios-publicos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ServicioPublicoController {
    
    @Autowired
    private ServicioPublicoRepository repo;
    
    @GetMapping
    public ResponseEntity<List<ServicioPublico>> obtenerTodos() {
        return ResponseEntity.ok(repo.findAll());
    }

    @PostMapping
    public ResponseEntity<ServicioPublico> crear(@RequestBody ServicioPublico item) {
        return ResponseEntity.ok(repo.save(item));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicioPublico> actualizar(@PathVariable String id, @RequestBody ServicioPublico item) {
        item.setSpId(id);
        return ResponseEntity.ok(repo.save(item));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<ServicioPublico>> obtenerPorEstado(@PathVariable String estado) {
        return ResponseEntity.ok(repo.findByEstado(estado));
    }
    
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<ServicioPublico>> obtenerPorTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(repo.findByTipoServicio(tipo));
    }
}
