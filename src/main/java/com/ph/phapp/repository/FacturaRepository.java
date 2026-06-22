package com.ph.phapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ph.phapp.model.Factura;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, String> {
    List<Factura> findByEstado(String estado);
    List<Factura> findByProveedorContainingIgnoreCase(String proveedor);
}
