package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardDto(
        long totalSolicitudes,
        Map<EstadoSolicitud, Long> distribucionPorEstado,
        long urgentesYCriticasAbiertas,
        BigDecimal ingresosResueltas,
        List<CargaTecnicoDto> cargaPorTecnico
) {
    public record CargaTecnicoDto(
            Long tecnicoId,
            String tecnicoNombre,
            EspecialidadTecnico especialidad,
            boolean activo,
            long cargaActiva
    ) {
    }
}
