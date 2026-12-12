package com.upsjb.soporte.ej01_calculo;

import org.springframework.stereotype.Component;

/**
 * Responsable exclusivo de validar las precondiciones de negocio antes del cálculo.
 */
@Component
public class ValidadorCalculoSolicitud {

    public static final int CANTIDAD_MINIMA_EQUIPOS = 1;
    public static final int CANTIDAD_MAXIMA_EQUIPOS = 10;

    public void validar(SolicitudCalculo solicitud) {
        if (solicitud == null) {
            throw new ValidacionNegocioException(
                    "SOLICITUD_NULA",
                    "Los datos de la solicitud para el cálculo no pueden ser nulos."
            );
        }
        if (solicitud.tipoServicio() == null) {
            throw new ValidacionNegocioException(
                    "TIPO_SERVICIO_NULO",
                    "El tipo de servicio es obligatorio."
            );
        }
        if (solicitud.prioridad() == null) {
            throw new ValidacionNegocioException(
                    "PRIORIDAD_NULA",
                    "La prioridad de la solicitud es obligatoria."
            );
        }
        if (solicitud.cantidadEquipos() < CANTIDAD_MINIMA_EQUIPOS
                || solicitud.cantidadEquipos() > CANTIDAD_MAXIMA_EQUIPOS) {
            throw new ValidacionNegocioException(
                    "CANTIDAD_EQUIPOS_INVALIDA",
                    String.format(
                            "La cantidad de equipos debe estar entre %d y %d. Valor recibido: %d.",
                            CANTIDAD_MINIMA_EQUIPOS,
                            CANTIDAD_MAXIMA_EQUIPOS,
                            solicitud.cantidadEquipos()
                    )
            );
        }
    }
}
