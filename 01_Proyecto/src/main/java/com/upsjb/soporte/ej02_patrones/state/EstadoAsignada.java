package com.upsjb.soporte.ej02_patrones.state;

import com.upsjb.soporte.ej02_patrones.SolicitudContexto;

/**
 * Estado concreto ASIGNADA.
 * Destinos permitidos: EN_ATENCION (técnico asignado) y CANCELADA (motivo obligatorio).
 */
public class EstadoAsignada implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.ASIGNADA;
    }

    @Override
    public EstadoSolicitudState iniciarAtencion(SolicitudContexto contexto) {
        if (contexto.getTecnicoAsignado() == null || contexto.getTecnicoAsignado().isBlank()) {
            throw new TransicionNoPermitidaException(
                    "TECNICO_NO_ASIGNADO",
                    "No es posible iniciar la atención sin un técnico previamente asignado."
            );
        }
        return new EstadoEnAtencion();
    }

    @Override
    public EstadoSolicitudState cancelar(SolicitudContexto contexto, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "MOTIVO_CANCELACION_OBLIGATORIO",
                    "Para cancelar una solicitud desde ASIGNADA es obligatorio registrar un motivo."
            );
        }
        contexto.establecerMotivoCancelacionInterno(motivo.trim());
        return new EstadoCancelada();
    }

    @Override
    public EstadoSolicitudState transicionarA(
            SolicitudContexto contexto,
            EstadoSolicitud destino,
            String tecnico,
            String detalle
    ) {
        if (destino == EstadoSolicitud.EN_ATENCION) {
            return iniciarAtencion(contexto);
        }
        if (destino == EstadoSolicitud.CANCELADA) {
            return cancelar(contexto, detalle);
        }
        return EstadoSolicitudState.super.transicionarA(contexto, destino, tecnico, detalle);
    }
}
