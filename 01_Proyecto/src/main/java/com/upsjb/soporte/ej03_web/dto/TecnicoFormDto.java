package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TecnicoFormDto {

    @NotBlank(message = "El nombre del técnico es obligatorio.")
    @Size(max = 120, message = "El nombre no debe exceder 120 caracteres.")
    private String nombre;

    @NotNull(message = "La especialidad es obligatoria.")
    private EspecialidadTecnico especialidad = EspecialidadTecnico.SOFTWARE;

    private boolean activo = true;

    public TecnicoFormDto() {
    }

    public TecnicoFormDto(String nombre, EspecialidadTecnico especialidad, boolean activo) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.activo = activo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public EspecialidadTecnico getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadTecnico especialidad) {
        this.especialidad = especialidad;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
