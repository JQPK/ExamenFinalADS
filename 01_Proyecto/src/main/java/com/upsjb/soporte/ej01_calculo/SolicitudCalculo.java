package com.upsjb.soporte.ej01_calculo;

/**
 * Datos de entrada inmutables requeridos para calcular el costo de una solicitud de soporte.
 */
public record SolicitudCalculo(
        TipoServicio tipoServicio,
        int cantidadEquipos,
        Prioridad prioridad,
        boolean clienteCorporativo
) {
    /**
     * Fábrica segura para entradas textuales que valida y convierte tipo de servicio y prioridad.
     */
    public static SolicitudCalculo desdeTexto(
            String tipoServicioTexto,
            int cantidadEquipos,
            String prioridadTexto,
            boolean clienteCorporativo
    ) {
        return new SolicitudCalculo(
                TipoServicio.desdeTexto(tipoServicioTexto),
                cantidadEquipos,
                Prioridad.desdeTexto(prioridadTexto),
                clienteCorporativo
        );
    }
}
