package com.upsjb.soporte.ej03_web.service;

import com.upsjb.soporte.ej01_calculo.CalculadoraCostoServicio;
import com.upsjb.soporte.ej01_calculo.DesgloseCosto;
import com.upsjb.soporte.ej01_calculo.SolicitudCalculo;
import com.upsjb.soporte.ej01_calculo.ValidacionNegocioException;
import com.upsjb.soporte.ej02_patrones.SolicitudContexto;
import com.upsjb.soporte.ej02_patrones.observer.EventoCambioEstado;
import com.upsjb.soporte.ej02_patrones.observer.PublicadorEventosEstado;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej02_patrones.state.TransicionNoPermitidaException;
import com.upsjb.soporte.ej03_web.dto.CambioEstadoDto;
import com.upsjb.soporte.ej03_web.dto.FiltroSolicitudDto;
import com.upsjb.soporte.ej03_web.dto.HistorialEstadoDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudCrearDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudEditarDto;
import com.upsjb.soporte.ej03_web.entity.Cliente;
import com.upsjb.soporte.ej03_web.entity.HistorialEstado;
import com.upsjb.soporte.ej03_web.entity.Solicitud;
import com.upsjb.soporte.ej03_web.entity.Tecnico;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.exception.RecursoNoEncontradoException;
import com.upsjb.soporte.ej03_web.repository.HistorialEstadoRepository;
import com.upsjb.soporte.ej03_web.repository.RegistroIdempotenciaRepository;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import com.upsjb.soporte.ej03_web.repository.SolicitudSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Servicio transaccional central compartido entre la aplicación Web MVC (Ej. 03)
 * y la API RESTful (Ej. 04). Reutiliza el cálculo del Ej. 01 y los patrones
 * State + Observer + Adapter del Ej. 02.
 */
@Service
public class SolicitudService {

    public static final int TAMANO_PAGINA_DEFECTO = 10;

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialEstadoRepository;
    private final RegistroIdempotenciaRepository registroIdempotenciaRepository;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;
    private final CalculadoraCostoServicio calculadoraCostoServicio;
    private final PublicadorEventosEstado publicadorEventosEstado;

    public SolicitudService(
            SolicitudRepository solicitudRepository,
            HistorialEstadoRepository historialEstadoRepository,
            RegistroIdempotenciaRepository registroIdempotenciaRepository,
            ClienteService clienteService,
            TecnicoService tecnicoService,
            CalculadoraCostoServicio calculadoraCostoServicio,
            PublicadorEventosEstado publicadorEventosEstado
    ) {
        this.solicitudRepository = solicitudRepository;
        this.historialEstadoRepository = historialEstadoRepository;
        this.registroIdempotenciaRepository = registroIdempotenciaRepository;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
        this.calculadoraCostoServicio = calculadoraCostoServicio;
        this.publicadorEventosEstado = publicadorEventosEstado;
    }

    @Transactional(readOnly = true)
    public Page<SolicitudDto> buscarPaginado(FiltroSolicitudDto filtro, int pagina, int tamano) {
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = tamano <= 0 ? TAMANO_PAGINA_DEFECTO : Math.min(tamano, 50);

        if (filtro != null && filtro.getFechaDesde() != null && filtro.getFechaHasta() != null
                && filtro.getFechaDesde().isAfter(filtro.getFechaHasta())) {
            throw new ValidacionNegocioException(
                    "RANGO_FECHAS_INVALIDO",
                    "La fecha inicial no puede ser posterior a la fecha final."
            );
        }

        Specification<Solicitud> spec = filtro == null
                ? Specification.where(null)
                : SolicitudSpecifications.conFiltros(
                filtro.getEstado(),
                filtro.getPrioridad(),
                filtro.getTecnicoId(),
                filtro.getClienteId(),
                filtro.getFechaDesde(),
                filtro.getFechaHasta()
        );

        Pageable pageable = PageRequest.of(
                paginaSegura,
                tamanoSeguro,
                Sort.by(Sort.Direction.DESC, "fechaRegistro").and(Sort.by(Sort.Direction.DESC, "id"))
        );

        return solicitudRepository.findAll(spec, pageable).map(SolicitudDto::desdeEntidad);
    }

    @Transactional(readOnly = true)
    public SolicitudDto buscarPorId(Long id) {
        return SolicitudDto.desdeEntidad(obtenerEntidadConRelaciones(id));
    }

    @Transactional(readOnly = true)
    public List<HistorialEstadoDto> obtenerHistorial(Long solicitudId) {
        if (!solicitudRepository.existsById(solicitudId)) {
            throw new RecursoNoEncontradoException(
                    "SOLICITUD_NO_ENCONTRADA",
                    "No se encontró la solicitud con ID: " + solicitudId
            );
        }
        return historialEstadoRepository.findBySolicitudIdOrderByFechaCambioAscIdAsc(solicitudId)
                .stream()
                .map(HistorialEstadoDto::desdeEntidad)
                .toList();
    }

    @Transactional
    public SolicitudDto registrar(SolicitudCrearDto dto) {
        if (dto.getClienteId() == null) {
            throw new ValidacionNegocioException("CLIENTE_OBLIGATORIO", "El cliente es obligatorio.");
        }
        Cliente cliente = clienteService.obtenerEntidad(dto.getClienteId());
        if (dto.getCantidadEquipos() == null) {
            throw new ValidacionNegocioException("CANTIDAD_OBLIGATORIA", "La cantidad de equipos es obligatoria.");
        }

        // Reutilización directa del cálculo del Ejercicio 01
        SolicitudCalculo calculo = new SolicitudCalculo(
                dto.getTipoServicio(),
                dto.getCantidadEquipos(),
                dto.getPrioridad(),
                cliente.esCorporativo()
        );
        DesgloseCosto desglose = calculadoraCostoServicio.calcular(calculo);

        LocalDateTime ahora = LocalDateTime.now();
        Long secuenciaCodigo = solicitudRepository.siguienteNumeroCodigo();
        String codigoDefinitivo = String.format("SOL-%d-%04d", LocalDate.now().getYear(), secuenciaCodigo);

        Solicitud solicitud = new Solicitud();
        solicitud.setCodigo(codigoDefinitivo);
        solicitud.setCliente(cliente);
        solicitud.setTecnico(null);
        solicitud.setTipoServicio(dto.getTipoServicio());
        solicitud.setCantidadEquipos(dto.getCantidadEquipos());
        solicitud.setPrioridad(dto.getPrioridad());
        solicitud.aplicarDesglose(desglose);
        solicitud.setEstado(EstadoSolicitud.REGISTRADA); // Estado inicial inmutable desde el cliente
        solicitud.setDescripcion(dto.getDescripcion() != null ? dto.getDescripcion().trim() : null);
        solicitud.setFechaRegistro(ahora);

        Solicitud guardada = solicitudRepository.saveAndFlush(solicitud);

        HistorialEstado historialInicial = new HistorialEstado(
                guardada,
                null,
                EstadoSolicitud.REGISTRADA,
                "Solicitud registrada en el sistema",
                ahora
        );
        historialEstadoRepository.saveAndFlush(historialInicial);

        return SolicitudDto.desdeEntidad(guardada);
    }

    @Transactional
    public SolicitudDto editar(Long id, SolicitudEditarDto dto) {
        Solicitud solicitud = obtenerEntidadConRelaciones(id);
        if (solicitud.esTerminal()) {
            throw new ConflictoNegocioException(
                    "SOLICITUD_TERMINAL_NO_EDITABLE",
                    "Las solicitudes en estado " + solicitud.getEstado() + " no pueden ser editadas."
            );
        }
        validarVersionEsperada(solicitud, dto.getVersion());

        if (solicitud.getTecnico() != null && !solicitud.getTecnico().esCompatibleCon(dto.getTipoServicio())) {
            throw new ConflictoNegocioException(
                    "TECNICO_INCOMPATIBLE",
                    "No se puede cambiar el tipo de servicio a " + dto.getTipoServicio()
                            + " porque el técnico asignado (" + solicitud.getTecnico().getNombre()
                            + ") tiene especialidad " + solicitud.getTecnico().getEspecialidad() + "."
            );
        }

        SolicitudCalculo calculo = new SolicitudCalculo(
                dto.getTipoServicio(),
                dto.getCantidadEquipos(),
                dto.getPrioridad(),
                solicitud.getCliente().esCorporativo()
        );
        DesgloseCosto desglose = calculadoraCostoServicio.calcular(calculo);

        solicitud.setTipoServicio(dto.getTipoServicio());
        solicitud.setCantidadEquipos(dto.getCantidadEquipos());
        solicitud.setPrioridad(dto.getPrioridad());
        solicitud.setDescripcion(dto.getDescripcion() != null ? dto.getDescripcion().trim() : null);
        solicitud.aplicarDesglose(desglose);

        return SolicitudDto.desdeEntidad(solicitudRepository.saveAndFlush(solicitud));
    }

    @Transactional
    public void eliminar(Long id) {
        Solicitud solicitud = obtenerEntidadConRelaciones(id);
        if (solicitud.esTerminal()) {
            throw new ConflictoNegocioException(
                    "SOLICITUD_TERMINAL_NO_ELIMINABLE",
                    "Las solicitudes en estado " + solicitud.getEstado() + " no pueden ser eliminadas."
            );
        }
        registroIdempotenciaRepository.deleteBySolicitudId(id);
        solicitudRepository.delete(solicitud);
    }

    /**
     * Cambia el estado de una solicitud en una única transacción atómica junto con
     * su registro en {@code historial_estado}, validando versión optimista,
     * compatibilidad del técnico y las reglas State del Ejercicio 02.
     * La notificación Observer se difiere al {@code afterCommit} de la transacción.
     */
    @Transactional
    public SolicitudDto cambiarEstado(Long id, CambioEstadoDto dto) {
        if (dto.getEstadoDestino() == null) {
            throw new ValidacionNegocioException("ESTADO_DESTINO_OBLIGATORIO", "El estado destino es obligatorio.");
        }
        if (dto.getVersion() == null) {
            throw new ValidacionNegocioException("VERSION_OBLIGATORIA", "La versión de la solicitud es obligatoria.");
        }

        Solicitud solicitud = obtenerEntidadConRelaciones(id);
        validarVersionEsperada(solicitud, dto.getVersion());

        Tecnico tecnicoParaAsignar = null;
        String nombreTecnicoParaEstado = solicitud.getTecnico() != null ? solicitud.getTecnico().getNombre() : null;

        if (dto.getEstadoDestino() == EstadoSolicitud.ASIGNADA) {
            // Primero permitir que el estado actual rechace transiciones ilegales (ej. desde terminal o repetición)
            if (solicitud.getEstado() == EstadoSolicitud.REGISTRADA) {
                if (dto.getTecnicoId() == null) {
                    throw new TransicionNoPermitidaException(
                            "TECNICO_OBLIGATORIO",
                            "Para asignar la solicitud es obligatorio seleccionar un técnico."
                    );
                }
                tecnicoParaAsignar = tecnicoService.obtenerEntidad(dto.getTecnicoId());
                if (!tecnicoParaAsignar.isActivo()) {
                    throw new ConflictoNegocioException(
                            "TECNICO_INACTIVO",
                            "No se puede asignar al técnico '" + tecnicoParaAsignar.getNombre()
                                    + "' porque se encuentra inactivo."
                    );
                }
                if (!tecnicoParaAsignar.esCompatibleCon(solicitud.getTipoServicio())) {
                    throw new ConflictoNegocioException(
                            "TECNICO_INCOMPATIBLE",
                            String.format(
                                    "El técnico '%s' (especialidad %s) no es compatible con una solicitud de %s.",
                                    tecnicoParaAsignar.getNombre(),
                                    tecnicoParaAsignar.getEspecialidad(),
                                    solicitud.getTipoServicio()
                            )
                    );
                }
                nombreTecnicoParaEstado = tecnicoParaAsignar.getNombre();
            }
        }

        // Reutilización directa del patrón State del Ejercicio 02 (sin publicar antes del commit)
        SolicitudCalculo datosCalculo = new SolicitudCalculo(
                solicitud.getTipoServicio(),
                solicitud.getCantidadEquipos(),
                solicitud.getPrioridad(),
                solicitud.getCliente().esCorporativo()
        );
        DesgloseCosto desgloseActual = new DesgloseCosto(
                solicitud.getTarifaBase(),
                java.math.BigDecimal.ZERO,
                solicitud.getDescuentoVolumen(),
                solicitud.getTarifaBase().subtract(solicitud.getDescuentoVolumen()),
                java.math.BigDecimal.ZERO,
                solicitud.getDescuentoCorporativo(),
                solicitud.getRecargoUrgencia(),
                solicitud.getCostoTotal(),
                solicitud.getCostoTotal()
        );

        SolicitudContexto contexto = SolicitudContexto.reconstruir(
                solicitud.getCodigo(),
                solicitud.getCliente().getCorreo(),
                datosCalculo,
                desgloseActual,
                solicitud.getEstado(),
                solicitud.getTecnico() != null ? solicitud.getTecnico().getNombre() : null,
                null
        );

        EventoCambioEstado evento = contexto.transicionarA(
                dto.getEstadoDestino(),
                nombreTecnicoParaEstado,
                dto.getDetalle()
        );

        // Aplicar cambios aceptados sobre la entidad JPA
        solicitud.setEstado(contexto.getEstadoActual());
        if (tecnicoParaAsignar != null) {
            solicitud.setTecnico(tecnicoParaAsignar);
        }
        if (contexto.getEstadoActual() == EstadoSolicitud.RESUELTA) {
            solicitud.setDiagnostico(contexto.getDiagnostico());
        }

        // Persistencia atómica: solicitud + historial en la misma transacción
        Solicitud actualizada = solicitudRepository.saveAndFlush(solicitud);

        HistorialEstado historial = new HistorialEstado(
                actualizada,
                evento.estadoAnterior(),
                evento.estadoNuevo(),
                evento.detalle(),
                evento.fechaCambio()
        );
        historialEstadoRepository.saveAndFlush(historial);

        // Publicación Observer (Notificación Adapter + Auditoría) únicamente tras commit exitoso
        publicarEventoDespuesDeCommit(evento);

        return SolicitudDto.desdeEntidad(actualizada);
    }

    private void validarVersionEsperada(Solicitud solicitud, Long versionEsperada) {
        if (!Objects.equals(solicitud.getVersion(), versionEsperada)) {
            throw new ConflictoNegocioException(
                    "CONFLICTO_VERSION",
                    String.format(
                            "La solicitud %s fue modificada por otra operación. Versión enviada: %d, versión actual: %d.",
                            solicitud.getCodigo(),
                            versionEsperada,
                            solicitud.getVersion()
                    )
            );
        }
    }

    private void publicarEventoDespuesDeCommit(EventoCambioEstado evento) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publicadorEventosEstado.publicar(evento);
                }
            });
        } else {
            publicadorEventosEstado.publicar(evento);
        }
    }

    public Solicitud obtenerEntidadConRelaciones(Long id) {
        return solicitudRepository.findConRelacionesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "SOLICITUD_NO_ENCONTRADA",
                        "No se encontró la solicitud con ID: " + id
                ));
    }
}
