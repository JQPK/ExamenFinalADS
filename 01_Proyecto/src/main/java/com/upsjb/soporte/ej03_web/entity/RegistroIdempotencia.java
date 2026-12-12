package com.upsjb.soporte.ej03_web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "registro_idempotencia")
public class RegistroIdempotencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String clave;

    @Column(name = "payload_hash", nullable = false, length = 64)
    private String payloadHash;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    public RegistroIdempotencia() {
    }

    public RegistroIdempotencia(String clave, String payloadHash, Long solicitudId) {
        this.clave = clave;
        this.payloadHash = payloadHash;
        this.solicitudId = solicitudId;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getClave() {
        return clave;
    }

    public String getPayloadHash() {
        return payloadHash;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
