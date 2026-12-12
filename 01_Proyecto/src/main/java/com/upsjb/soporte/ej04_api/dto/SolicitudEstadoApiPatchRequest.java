package com.upsjb.soporte.ej04_api.dto;

import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para {@code PATCH /api/solicitudes/{id}/estado}.
 * Admite enviar el texto requerido en {@code detalle} o en los alias semánticos
 * {@code motivo}, {@code diagnostico} u {@code observacion}.
 */
public record SolicitudEstadoApiPatchRequest(
        @NotNull(message = "El campo estadoDestino es obligatorio.")
        EstadoSolicitud estadoDestino,

        @NotNull(message = "El campo version es obligatorio para control de concurrencia optimista.")
        Long version,

        Long tecnicoId,

        @Size(max = 500, message = "El detalle no debe exceder 500 caracteres.")
        String detalle,

        @Size(max = 500, message = "El motivo no debe exceder 500 caracteres.")
        String motivo,

        @Size(max = 500, message = "El diagnóstico no debe exceder 500 caracteres.")
        String diagnostico,

        @Size(max = 500, message = "La observación no debe exceder 500 caracteres.")
        String observacion
) {
    public String resolverDetalleEfectivo() {
        if (detalle != null && !detalle.isBlank()) {
            return detalle;
        }
        if (diagnostico != null && !diagnostico.isBlank()) {
            return diagnostico;
        }
        if (motivo != null && !motivo.isBlank()) {
            return motivo;
        }
        if (observacion != null && !observacion.isBlank()) {
            return observacion;
        }
        return null;
    }
}
