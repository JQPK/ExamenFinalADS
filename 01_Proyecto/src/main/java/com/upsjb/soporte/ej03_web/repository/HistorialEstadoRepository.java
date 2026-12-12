package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej03_web.entity.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    // Query Method real #9: historial cronológico por solicitud
    List<HistorialEstado> findBySolicitudIdOrderByFechaCambioAscIdAsc(Long solicitudId);
}
