package com.ph.phapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ph.phapp.model.ApartamentoParqueadero;
import com.ph.phapp.repository.ApartamentoParqueaderoRepository;

@RestController
@RequestMapping("/api/parqueaderos")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ApartamentoParqueaderoController {
    
    @Autowired
    private ApartamentoParqueaderoRepository repo;
    
    @GetMapping
    public ResponseEntity<List<ApartamentoParqueadero>> obtenerTodos() {
        return ResponseEntity.ok(repo.findAll());
    }
    
    @GetMapping("/apartamento/{aptoId}")
    public ResponseEntity<List<ApartamentoParqueadero>> obtenerPorApartamento(@PathVariable Integer aptoId) {
        return ResponseEntity.ok(repo.findByApartamentoAptoId(aptoId));
    }
}
