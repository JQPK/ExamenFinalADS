package com.upsjb.soporte.ej02_patrones.state;

import com.upsjb.soporte.ej02_patrones.SolicitudContexto;

/**
 * Estado concreto REGISTRADA.
 * Destinos permitidos: ASIGNADA (técnico obligatorio) y CANCELADA (motivo obligatorio).
 */
public class EstadoRegistrada implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.REGISTRADA;
    }

    @Override
    public EstadoSolicitudState asignar(SolicitudContexto contexto, String tecnico) {
        if (tecnico == null || tecnico.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "TECNICO_OBLIGATORIO",
                    "Para pasar de REGISTRADA a ASIGNADA es obligatorio indicar un técnico."
            );
        }
        contexto.establecerTecnicoInterno(tecnico.trim());
        return new EstadoAsignada();
    }

    @Override
    public EstadoSolicitudState cancelar(SolicitudContexto contexto, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "MOTIVO_CANCELACION_OBLIGATORIO",
                    "Para cancelar una solicitud desde REGISTRADA es obligatorio registrar un motivo."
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
        if (destino == EstadoSolicitud.ASIGNADA) {
            return asignar(contexto, tecnico);
        }
        if (destino == EstadoSolicitud.CANCELADA) {
            return cancelar(contexto, detalle);
        }
        return EstadoSolicitudState.super.transicionarA(contexto, destino, tecnico, detalle);
    }
}
