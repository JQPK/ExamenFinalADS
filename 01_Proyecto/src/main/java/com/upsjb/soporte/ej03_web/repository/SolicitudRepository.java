package com.upsjb.soporte.ej03_web.repository;

import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.entity.Solicitud;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long>, JpaSpecificationExecutor<Solicitud> {

    // Query Method real #5: restricción de eliminación de clientes con solicitudes
    boolean existsByClienteId(Long clienteId);

    // Query Method real #6: restricción de eliminación de técnicos con solicitudes
    boolean existsByTecnicoId(Long tecnicoId);

    // Query Method real #7: conteo dinámico por estado para el dashboard
    long countByEstado(EstadoSolicitud estado);

    // Query Method real #8: conteo de solicitudes urgentes/críticas no terminales
    long countByPrioridadInAndEstadoNotIn(
            Collection<Prioridad> prioridades,
            Collection<EstadoSolicitud> estadosTerminales
    );

    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    @Override
    Page<Solicitud> findAll(Specification<Solicitud> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    @Query("SELECT s FROM Solicitud s WHERE s.id = :id")
    Optional<Solicitud> findConRelacionesById(@Param("id") Long id);

    @Query("SELECT COALESCE(SUM(s.costoTotal), 0) FROM Solicitud s WHERE s.estado = :estado")
    BigDecimal sumarCostoTotalPorEstado(@Param("estado") EstadoSolicitud estado);

    @Query("""
            SELECT t.id AS tecnicoId,
                   t.nombre AS tecnicoNombre,
                   t.especialidad AS especialidad,
                   t.activo AS activo,
                   COUNT(s.id) AS cargaActiva
            FROM Tecnico t
            LEFT JOIN Solicitud s
                ON s.tecnico = t AND s.estado IN :estadosActivos
            GROUP BY t.id, t.nombre, t.especialidad, t.activo
            ORDER BY COUNT(s.id) DESC, t.nombre ASC
            """)
    List<CargaTecnicoProjection> obtenerCargaPorTecnico(@Param("estadosActivos") Collection<EstadoSolicitud> estadosActivos);

    @Query(value = "SELECT nextval('seq_codigo_solicitud')", nativeQuery = true)
    Long siguienteNumeroCodigo();

    interface CargaTecnicoProjection {
        Long getTecnicoId();
        String getTecnicoNombre();
        com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico getEspecialidad();
        boolean isActivo();
        long getCargaActiva();
    }
}
