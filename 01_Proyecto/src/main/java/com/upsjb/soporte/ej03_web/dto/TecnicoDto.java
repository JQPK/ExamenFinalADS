package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico;
import com.upsjb.soporte.ej03_web.entity.Tecnico;

public record TecnicoDto(
        Long id,
        String nombre,
        EspecialidadTecnico especialidad,
        boolean activo
) {
    public static TecnicoDto desdeEntidad(Tecnico t) {
        return new TecnicoDto(t.getId(), t.getNombre(), t.getEspecialidad(), t.isActivo());
    }
}
