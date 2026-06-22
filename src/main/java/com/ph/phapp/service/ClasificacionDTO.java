package com.ph.phapp.service;

public class ClasificacionDTO {
    private String intencion;
    private double confianza;

    public ClasificacionDTO() {
    }

    public ClasificacionDTO(String intencion, double confianza) {
        this.intencion = intencion;
        this.confianza = confianza;
    }

    public String getIntencion() {
        return intencion;
    }

    public void setIntencion(String intencion) {
        this.intencion = intencion;
    }

    public double getConfianza() {
        return confianza;
    }

    public void setConfianza(double confianza) {
        this.confianza = confianza;
    }
}
