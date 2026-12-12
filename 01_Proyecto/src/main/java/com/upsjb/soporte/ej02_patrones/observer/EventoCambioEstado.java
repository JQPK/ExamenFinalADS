package com.upsjb.soporte.ej02_patrones.observer;

import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;

import java.time.LocalDateTime;

/**
 * Evento inmutable emitido exactamente una vez por cada transición de estado aceptada.
 */
public record EventoCambioEstado(
        String solicitudId,
        String correoCliente,
        EstadoSolicitud estadoAnterior,
        EstadoSolicitud estadoNuevo,
        String detalle,
        LocalDateTime fechaCambio
) {
}
