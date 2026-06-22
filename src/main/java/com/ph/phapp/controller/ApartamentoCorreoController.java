package com.ph.phapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ph.phapp.model.ApartamentoCorreo;
import com.ph.phapp.repository.ApartamentoCorreoRepository;

@RestController
@RequestMapping("/api/correos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApartamentoCorreoController {
    
    @Autowired
    private ApartamentoCorreoRepository repo;
    
    @GetMapping
    public ResponseEntity<List<ApartamentoCorreo>> obtenerTodos() {
        return ResponseEntity.ok(repo.findAll());
    }
    
    @GetMapping("/apartamento/{aptoId}")
    public ResponseEntity<List<ApartamentoCorreo>> obtenerPorApartamento(@PathVariable Integer aptoId) {
        return ResponseEntity.ok(repo.findByApartamentoAptoId(aptoId));
    }
}
