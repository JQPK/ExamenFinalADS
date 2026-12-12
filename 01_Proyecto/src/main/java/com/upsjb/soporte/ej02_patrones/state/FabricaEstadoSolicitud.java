package com.upsjb.soporte.ej02_patrones.state;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Reconstruye la instancia concreta de {@link EstadoSolicitudState} a partir del
 * valor persistido en base de datos, manteniendo desacopladas las reglas de transición.
 */
public final class FabricaEstadoSolicitud {

    private static final Map<EstadoSolicitud, Supplier<EstadoSolicitudState>> PROVEEDORES =
            new EnumMap<>(EstadoSolicitud.class);

    static {
        PROVEEDORES.put(EstadoSolicitud.REGISTRADA, EstadoRegistrada::new);
        PROVEEDORES.put(EstadoSolicitud.ASIGNADA, EstadoAsignada::new);
        PROVEEDORES.put(EstadoSolicitud.EN_ATENCION, EstadoEnAtencion::new);
        PROVEEDORES.put(EstadoSolicitud.EN_ESPERA, EstadoEnEspera::new);
        PROVEEDORES.put(EstadoSolicitud.RESUELTA, EstadoResuelta::new);
        PROVEEDORES.put(EstadoSolicitud.CANCELADA, EstadoCancelada::new);
    }

    private FabricaEstadoSolicitud() {
    }

    public static EstadoSolicitudState crear(EstadoSolicitud estado) {
        if (estado == null) {
            throw new TransicionNoPermitidaException(
                    "ESTADO_NULO",
                    "El estado de la solicitud no puede ser nulo."
            );
        }
        return PROVEEDORES.get(estado).get();
    }
}
