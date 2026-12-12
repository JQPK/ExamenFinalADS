package com.upsjb.soporte.ej03_web.service;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.dto.DashboardDto;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio compartido por el Dashboard Web (Ej. 03) y GET /api/dashboard (Ej. 04).
 * Todos los indicadores se calculan dinámicamente desde PostgreSQL.
 */
@Service
public class DashboardService {

    private static final List<Prioridad> PRIORIDADES_ALTA_URGENCIA =
            List.of(Prioridad.URGENTE, Prioridad.CRITICA);

    private static final List<EstadoSolicitud> ESTADOS_TERMINALES =
            List.of(EstadoSolicitud.RESUELTA, EstadoSolicitud.CANCELADA);

    private static final List<EstadoSolicitud> ESTADOS_CARGA_TECNICO =
            List.of(EstadoSolicitud.ASIGNADA, EstadoSolicitud.EN_ATENCION, EstadoSolicitud.EN_ESPERA);

    private final SolicitudRepository solicitudRepository;

    public DashboardService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    @Transactional(readOnly = true)
    public DashboardDto obtenerIndicadores() {
        long totalSolicitudes = solicitudRepository.count();

        Map<EstadoSolicitud, Long> distribucion = new EnumMap<>(EstadoSolicitud.class);
        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            distribucion.put(estado, solicitudRepository.countByEstado(estado));
        }

        long urgentesYCriticasAbiertas = solicitudRepository.countByPrioridadInAndEstadoNotIn(
                PRIORIDADES_ALTA_URGENCIA,
                ESTADOS_TERMINALES
        );

        BigDecimal ingresosResueltas = solicitudRepository
                .sumarCostoTotalPorEstado(EstadoSolicitud.RESUELTA)
                .setScale(2, RoundingMode.HALF_UP);

        List<DashboardDto.CargaTecnicoDto> cargaPorTecnico = solicitudRepository
                .obtenerCargaPorTecnico(ESTADOS_CARGA_TECNICO)
                .stream()
                .map(p -> new DashboardDto.CargaTecnicoDto(
                        p.getTecnicoId(),
                        p.getTecnicoNombre(),
                        p.getEspecialidad(),
                        p.isActivo(),
                        p.getCargaActiva()
                ))
                .toList();

        return new DashboardDto(
                totalSolicitudes,
                distribucion,
                urgentesYCriticasAbiertas,
                ingresosResueltas,
                cargaPorTecnico
        );
    }
}
