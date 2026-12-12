package com.upsjb.soporte.ej04_api.dto;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SolicitudApiCreateRequest(
        @NotNull(message = "El identificador del cliente (clienteId) es obligatorio.")
        Long clienteId,

        @NotNull(message = "El tipo de servicio es obligatorio (SOFTWARE o HARDWARE).")
        TipoServicio tipoServicio,

        @NotNull(message = "La cantidad de equipos es obligatoria.")
        @Min(value = 1, message = "La cantidad de equipos debe ser al menos 1.")
        @Max(value = 10, message = "La cantidad de equipos no puede exceder 10.")
        Integer cantidadEquipos,

        @NotNull(message = "La prioridad es obligatoria (NORMAL, URGENTE o CRITICA).")
        Prioridad prioridad,

        @Size(max = 500, message = "La descripción no debe exceder 500 caracteres.")
        String descripcion
) {
}
