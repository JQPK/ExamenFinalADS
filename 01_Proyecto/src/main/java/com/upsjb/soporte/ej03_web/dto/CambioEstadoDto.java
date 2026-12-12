package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CambioEstadoDto {

    @NotNull(message = "El estado destino es obligatorio.")
    private EstadoSolicitud estadoDestino;

    @NotNull(message = "La versión actual de la solicitud es obligatoria.")
    private Long version;

    private Long tecnicoId;

    @Size(max = 500, message = "El detalle no debe exceder 500 caracteres.")
    private String detalle;

    public CambioEstadoDto() {
    }

    public CambioEstadoDto(EstadoSolicitud estadoDestino, Long version, Long tecnicoId, String detalle) {
        this.estadoDestino = estadoDestino;
        this.version = version;
        this.tecnicoId = tecnicoId;
        this.detalle = detalle;
    }

    public EstadoSolicitud getEstadoDestino() {
        return estadoDestino;
    }

    public void setEstadoDestino(EstadoSolicitud estadoDestino) {
        this.estadoDestino = estadoDestino;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}
