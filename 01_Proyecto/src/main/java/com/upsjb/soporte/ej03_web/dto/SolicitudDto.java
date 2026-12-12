package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.entity.Solicitud;
import com.upsjb.soporte.ej03_web.entity.TipoCliente;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudDto(
        Long id,
        String codigo,
        Long clienteId,
        String clienteNombre,
        String clienteCorreo,
        TipoCliente clienteTipo,
        Long tecnicoId,
        String tecnicoNombre,
        TipoServicio tipoServicio,
        Integer cantidadEquipos,
        Prioridad prioridad,
        BigDecimal tarifaBase,
        BigDecimal descuentoVolumen,
        BigDecimal descuentoCorporativo,
        BigDecimal recargoUrgencia,
        BigDecimal costoTotal,
        EstadoSolicitud estado,
        String descripcion,
        String diagnostico,
        LocalDateTime fechaRegistro,
        Long version
) {
    public static SolicitudDto desdeEntidad(Solicitud s) {
        return new SolicitudDto(
                s.getId(),
                s.getCodigo(),
                s.getCliente().getId(),
                s.getCliente().getNombre(),
                s.getCliente().getCorreo(),
                s.getCliente().getTipo(),
                s.getTecnico() != null ? s.getTecnico().getId() : null,
                s.getTecnico() != null ? s.getTecnico().getNombre() : null,
                s.getTipoServicio(),
                s.getCantidadEquipos(),
                s.getPrioridad(),
                s.getTarifaBase(),
                s.getDescuentoVolumen(),
                s.getDescuentoCorporativo(),
                s.getRecargoUrgencia(),
                s.getCostoTotal(),
                s.getEstado(),
                s.getDescripcion(),
                s.getDiagnostico(),
                s.getFechaRegistro(),
                s.getVersion()
        );
    }

    public boolean esTerminal() {
        return estado != null && estado.esTerminal();
    }
}
