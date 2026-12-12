package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SolicitudEditarDto {

    @NotNull(message = "El tipo de servicio es obligatorio.")
    private TipoServicio tipoServicio;

    @NotNull(message = "La cantidad de equipos es obligatoria.")
    @Min(value = 1, message = "La cantidad mínima es 1 equipo.")
    @Max(value = 10, message = "La cantidad máxima es 10 equipos.")
    private Integer cantidadEquipos;

    @NotNull(message = "La prioridad es obligatoria.")
    private Prioridad prioridad;

    @Size(max = 500, message = "La descripción no debe exceder 500 caracteres.")
    private String descripcion;

    @NotNull(message = "La versión de control de concurrencia es obligatoria.")
    private Long version;

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public Integer getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(Integer cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
