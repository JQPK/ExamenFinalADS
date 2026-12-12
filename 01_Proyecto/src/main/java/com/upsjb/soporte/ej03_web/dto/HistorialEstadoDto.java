package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.entity.HistorialEstado;

import java.time.LocalDateTime;

public record HistorialEstadoDto(
        Long id,
        Long solicitudId,
        EstadoSolicitud estadoAnterior,
        EstadoSolicitud estadoNuevo,
        String detalle,
        LocalDateTime fechaCambio
) {
    public static HistorialEstadoDto desdeEntidad(HistorialEstado h) {
        return new HistorialEstadoDto(
                h.getId(),
                h.getSolicitud().getId(),
                h.getEstadoAnterior(),
                h.getEstadoNuevo(),
                h.getDetalle(),
                h.getFechaCambio()
        );
    }
}
