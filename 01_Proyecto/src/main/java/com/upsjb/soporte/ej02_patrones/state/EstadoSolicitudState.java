package com.upsjb.soporte.ej02_patrones.state;

import com.upsjb.soporte.ej02_patrones.SolicitudContexto;

/**
 * Patrón State: interfaz común para los seis estados concretos de una solicitud.
 * Cada implementación encapsula sus propias transiciones permitidas y validaciones,
 * eliminando condicionales o switch centralizados.
 */
public interface EstadoSolicitudState {

    EstadoSolicitud getEstado();

    default EstadoSolicitudState asignar(SolicitudContexto contexto, String tecnico) {
        throw rechazarTransicion(EstadoSolicitud.ASIGNADA);
    }

    default EstadoSolicitudState iniciarAtencion(SolicitudContexto contexto) {
        throw rechazarTransicion(EstadoSolicitud.EN_ATENCION);
    }

    default EstadoSolicitudState ponerEnEspera(SolicitudContexto contexto, String motivo) {
        throw rechazarTransicion(EstadoSolicitud.EN_ESPERA);
    }

    default EstadoSolicitudState reanudarAtencion(SolicitudContexto contexto, String observacionReanudacion) {
        throw rechazarTransicion(EstadoSolicitud.EN_ATENCION);
    }

    default EstadoSolicitudState resolver(SolicitudContexto contexto, String diagnostico) {
        throw rechazarTransicion(EstadoSolicitud.RESUELTA);
    }

    default EstadoSolicitudState cancelar(SolicitudContexto contexto, String motivo) {
        throw rechazarTransicion(EstadoSolicitud.CANCELADA);
    }

    /**
     * Despacho polimórfico hacia un estado destino solicitado por la capa Web o REST.
     * Cada estado concreto evalúa únicamente sus propios destinos válidos.
     */
    default EstadoSolicitudState transicionarA(
            SolicitudContexto contexto,
            EstadoSolicitud destino,
            String tecnico,
            String detalle
    ) {
        if (destino == null) {
            throw new TransicionNoPermitidaException(
                    "ESTADO_DESTINO_OBLIGATORIO",
                    "El estado destino es obligatorio para ejecutar una transición."
            );
        }
        throw rechazarTransicion(destino);
    }

    default TransicionNoPermitidaException rechazarTransicion(EstadoSolicitud destino) {
        if (getEstado().esTerminal()) {
            return new TransicionNoPermitidaException(
                    "ESTADO_TERMINAL",
                    String.format("La solicitud se encuentra en estado terminal %s y no admite transición a %s.",
                            getEstado(), destino)
            );
        }
        if (getEstado() == destino) {
            return new TransicionNoPermitidaException(
                    "REPETICION_ESTADO",
                    String.format("No se permite repetir el mismo estado actual (%s).", getEstado())
            );
        }
        return new TransicionNoPermitidaException(
                "TRANSICION_NO_PERMITIDA",
                String.format("Transición no permitida de %s a %s.", getEstado(), destino)
        );
    }
}
