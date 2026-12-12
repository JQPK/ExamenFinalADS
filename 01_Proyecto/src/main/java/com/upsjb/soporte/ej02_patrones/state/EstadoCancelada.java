package com.upsjb.soporte.ej02_patrones.state;

/**
 * Estado terminal CANCELADA. Rechaza toda transición, incluida su propia repetición.
 */
public class EstadoCancelada implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.CANCELADA;
    }
}
