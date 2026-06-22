package com.ph.phapp.service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ph.phapp.model.Cuota;
import com.ph.phapp.repository.CuotaRepository;

@Service
public class CuotaService {
    
    @Autowired
    private CuotaRepository cuotaRepository;
    
    public List<Cuota> obtenerTodas() {
        return cuotaRepository.findAll();
    }
    
    public Optional<Cuota> obtenerPorId(Long id) {
        return cuotaRepository.findById(id);
    }
    
    public Cuota crear(Cuota cuota) {
        return cuotaRepository.save(cuota);
    }
    
    public Cuota actualizar(Long id, Cuota cuota) {
        cuota.setId(id);
        return cuotaRepository.save(cuota);
    }
    
    public void eliminar(Long id) {
        cuotaRepository.deleteById(id);
    }
    
 public List<Cuota> obtenerPorApartamento(Integer aptoId) {
    return cuotaRepository.findByApartamentoAptoId(aptoId);
}
    
    public List<Cuota> obtenerPendientes() {
        return cuotaRepository.findByEstado("PENDIENTE");
    }
    
    public List<Cuota> obtenerVencidas() {
        return cuotaRepository.findByEstado("VENCIDA");
    }
    
   public List<Cuota> obtenerPagadas() {
    return cuotaRepository.findByEstado("PAGADA");
}

public List<Cuota> obtenerPendientesPorApartamento(Integer aptoId) {
    return cuotaRepository.findByApartamentoAptoIdAndEstado(aptoId, "PENDIENTE");
}

public List<Cuota> obtenerVencidasPorApartamento(Integer aptoId) {
    return cuotaRepository.findByApartamentoAptoIdAndEstado(aptoId, "VENCIDA");
}

public List<Cuota> obtenerPagadasPorApartamento(Integer aptoId) {
    return cuotaRepository.findByApartamentoAptoIdAndEstado(aptoId, "PAGADA");
}
    /**
     * Registra el pago de una cuota
     */
    public Cuota registrarPago(Long cuotaId) {
        Optional<Cuota> cuotaOpt = cuotaRepository.findById(cuotaId);
        if (cuotaOpt.isPresent()) {
            Cuota cuota = cuotaOpt.get();
            cuota.setEstado("PAGADA");
            cuota.setFechaPago(LocalDateTime.now());
            return cuotaRepository.save(cuota);
        }
        return null;
    }
    
    /**
     * Genera el descripción de la cuota basada en el mes
     */
    public String generarDescripcion(YearMonth mesPago, String tipo) {
        return "Cuota " + tipo.toLowerCase() + " " + mesPago.getMonth().toString().toLowerCase() 
               + " " + mesPago.getYear();
    }
}
