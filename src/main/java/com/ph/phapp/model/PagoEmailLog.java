package com.ph.phapp.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pago_email_log")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoEmailLog {

    @Id
    @Column(name = "gmail_message_id")
    private String gmailMessageId;

    @Column(name = "email_from")
    private String emailFrom;

    @Column(name = "asunto")
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String monto;

    @Column(columnDefinition = "TEXT")
    private String referencia;

    @Column(name = "fecha_pago")
    private String fechaPago;

    @Column(name = "resultado")
    private String resultado; // VALIDADO_AUTOMATICO, PENDIENTE_REVISION, ERROR, IGNORADO

    @Column(name = "procesado")
    private Boolean procesado;

    @Column(name = "fecha_procesamiento")
    private LocalDateTime fechaProcesamiento;

    @Column(columnDefinition = "TEXT")
    private String detalleError;

    @Column(name = "apto_id")
    private Integer aptoId;

    @Column(name = "pago_id")
    private String pagoId;
}
