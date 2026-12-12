package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.entity.Solicitud;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Especificaciones JPA para filtros combinables sobre solicitudes.
 * Las fechas inicial y final se aplican de forma inclusiva (día completo).
 */
public final class SolicitudSpecifications {

    private SolicitudSpecifications() {
    }

    public static Specification<Solicitud> conFiltros(
            EstadoSolicitud estado,
            Prioridad prioridad,
            Long tecnicoId,
            Long clienteId,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (estado != null) {
                predicados.add(cb.equal(root.get("estado"), estado));
            }
            if (prioridad != null) {
                predicados.add(cb.equal(root.get("prioridad"), prioridad));
            }
            if (tecnicoId != null) {
                predicados.add(cb.equal(root.get("tecnico").get("id"), tecnicoId));
            }
            if (clienteId != null) {
                predicados.add(cb.equal(root.get("cliente").get("id"), clienteId));
            }
            if (fechaDesde != null) {
                LocalDateTime inicioDia = fechaDesde.atStartOfDay();
                predicados.add(cb.greaterThanOrEqualTo(root.get("fechaRegistro"), inicioDia));
            }
            if (fechaHasta != null) {
                // Límite exclusivo al inicio del día siguiente => incluye todo el día final
                LocalDateTime inicioDiaSiguiente = fechaHasta.plusDays(1).atStartOfDay();
                predicados.add(cb.lessThan(root.get("fechaRegistro"), inicioDiaSiguiente));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
