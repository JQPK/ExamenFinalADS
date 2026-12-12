package com.upsjb.soporte.ej02_patrones.state;

import com.upsjb.soporte.ej02_patrones.SolicitudContexto;

/**
 * Estado concreto EN_ATENCION.
 * Destinos permitidos: RESUELTA (diagnóstico obligatorio) y EN_ESPERA (motivo obligatorio).
 */
public class EstadoEnAtencion implements EstadoSolicitudState {

    @Override
    public EstadoSolicitud getEstado() {
        return EstadoSolicitud.EN_ATENCION;
    }

    @Override
    public EstadoSolicitudState resolver(SolicitudContexto contexto, String diagnostico) {
        if (diagnostico == null || diagnostico.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "DIAGNOSTICO_OBLIGATORIO",
                    "Para resolver la solicitud es obligatorio registrar el diagnóstico técnico."
            );
        }
        contexto.establecerDiagnosticoInterno(diagnostico.trim());
        return new EstadoResuelta();
    }

    @Override
    public EstadoSolicitudState ponerEnEspera(SolicitudContexto contexto, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new TransicionNoPermitidaException(
                    "MOTIVO_ESPERA_OBLIGATORIO",
                    "Para colocar la solicitud en espera es obligatorio indicar un motivo."
            );
        }
        // Una solicitud en espera conserva su técnico asignado.
        return new EstadoEnEspera();
    }

    @Override
    public EstadoSolicitudState transicionarA(
            SolicitudContexto contexto,
            EstadoSolicitud destino,
            String tecnico,
            String detalle
    ) {
        if (destino == EstadoSolicitud.RESUELTA) {
            return resolver(contexto, detalle);
        }
        if (destino == EstadoSolicitud.EN_ESPERA) {
            return ponerEnEspera(contexto, detalle);
        }
        return EstadoSolicitudState.super.transicionarA(contexto, destino, tecnico, detalle);
    }
}
