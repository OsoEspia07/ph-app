package com.ph.phapp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ph.phapp.model.Residente;
import com.ph.phapp.repository.ResidenteRepository;

@Service
public class ResidenteService {
    
    @Autowired
    private ResidenteRepository residenteRepository;
    
    public List<Residente> obtenerTodos() {
        return residenteRepository.findAll();
    }
    
    public Optional<Residente> obtenerPorId(Long id) {
        return residenteRepository.findById(id);
    }
    
    public Residente crear(Residente residente) {
        return residenteRepository.save(residente);
    }
    
    public Residente actualizar(Long id, Residente residente) {
        residente.setId(id);
        return residenteRepository.save(residente);
    }
    
    public void eliminar(Long id) {
        residenteRepository.deleteById(id);
    }
    
    public List<Residente> obtenerPorApartamento(Integer aptoId) {
    return residenteRepository.findByApartamentoAptoId(aptoId);
}
    
    public Residente obtenerPorEmail(String email) {
        return residenteRepository.findByEmail(email);
    }
    
    public List<Residente> obtenerActivos() {
        return residenteRepository.findByActivo(true);
    }
    
    public List<Residente> obtenerInactivos() {
        return residenteRepository.findByActivo(false);
    }
}
