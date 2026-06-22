package com.ph.phapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ph.phapp.model.Apartamento;
import com.ph.phapp.repository.ApartamentoRepository;

@Service
public class ApartamentoService {
    
    @Autowired
    private ApartamentoRepository apartamentoRepository;
    
    public List<Apartamento> obtenerTodos() {
        return apartamentoRepository.findAll();
    }
    
    public Optional<Apartamento> obtenerPorId(Long id) {
        return apartamentoRepository.findById(id);
    }
    
    public List<Apartamento> obtenerPorPropietario(String propietario) {
        return apartamentoRepository.findByPropietarioContainingIgnoreCase(propietario);
    }

    public Apartamento guardar(Apartamento apartamento) {
        return apartamentoRepository.save(apartamento);
    }

    public void eliminar(Long id) {
        apartamentoRepository.deleteById(id);
    }
}
