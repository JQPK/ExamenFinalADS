package com.upsjb.soporte.ej02_patrones.state;

/**
 * Estado terminal RESUELTA. Rechaza toda transición, incluida su propia repetición.
 */
public class EstadoResuelta implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.RESUELTA;
    }
}
