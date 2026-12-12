package com.upsjb.soporte.ej02_patrones.state;

import com.upsjb.soporte.ej02_patrones.SolicitudContexto;

/**
 * Estado concreto EN_ESPERA.
 * Destino permitido: EN_ATENCION (observación de reanudación obligatoria; conserva técnico).
 */
public class EstadoEnEspera implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.EN_ESPERA;
    }

    @Override
    public EstadoSolicitudState reanudarAtencion(SolicitudContexto contexto, String observacionReanudacion) {
        if (observacionReanudacion == null || observacionReanudacion.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "OBSERVACION_REANUDACION_OBLIGATORIA",
                    "Para reanudar la atención desde EN_ESPERA es obligatorio registrar una observación."
            );
        }
        if (contexto.getTecnicoAsignado() == null || contexto.getTecnicoAsignado().isBlank()) {
            throw new TransicionNoPermitidaException(
                    "TECNICO_NO_ASIGNADO",
                    "La solicitud en espera debe conservar un técnico asignado para reanudar la atención."
            );
        }
        return new EstadoEnAtencion();
    }

    @Override
    public EstadoSolicitudState transicionarA(
            SolicitudContexto contexto,
            EstadoSolicitud destino,
            String tecnico,
            String detalle
    ) {
        if (destino == EstadoSolicitud.EN_ATENCION) {
            return reanudarAtencion(contexto, detalle);
        }
        return EstadoSolicitudState.super.transicionarA(contexto, destino, tecnico, detalle);
    }
}
