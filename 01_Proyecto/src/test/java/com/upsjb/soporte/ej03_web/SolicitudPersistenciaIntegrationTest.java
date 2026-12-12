package com.upsjb.soporte.ej03_web;

import com.upsjb.soporte.PostgresIntegrationTestBase;
import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorAuditoria;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorNotificacionCliente;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej03_web.dto.CambioEstadoDto;
import com.upsjb.soporte.ej03_web.dto.ClienteFormDto;
import com.upsjb.soporte.ej03_web.dto.DashboardDto;
import com.upsjb.soporte.ej03_web.dto.FiltroSolicitudDto;
import com.upsjb.soporte.ej03_web.dto.HistorialEstadoDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudCrearDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudDto;
import com.upsjb.soporte.ej03_web.dto.SolicitudEditarDto;
import com.upsjb.soporte.ej03_web.entity.EspecialidadTecnico;
import com.upsjb.soporte.ej03_web.entity.HistorialEstado;
import com.upsjb.soporte.ej03_web.entity.TipoCliente;
import com.upsjb.soporte.ej03_web.exception.ConflictoNegocioException;
import com.upsjb.soporte.ej03_web.repository.ClienteRepository;
import com.upsjb.soporte.ej03_web.repository.HistorialEstadoRepository;
import com.upsjb.soporte.ej03_web.repository.SolicitudRepository;
import com.upsjb.soporte.ej03_web.repository.TecnicoRepository;
import com.upsjb.soporte.ej03_web.service.ClienteService;
import com.upsjb.soporte.ej03_web.service.DashboardService;
import com.upsjb.soporte.ej03_web.service.SolicitudService;
import com.upsjb.soporte.ej03_web.service.TecnicoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Ejercicio 03 - Pruebas de integración contra PostgreSQL real (Flyway, JPA, Rollback, @Version, Filtros, Dashboard)")
class SolicitudPersistenciaIntegrationTest extends PostgresIntegrationTestBase {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private TecnicoRepository tecnicoRepository;
    @Autowired
    private SolicitudRepository solicitudRepository;
    @SpyBean
    private HistorialEstadoRepository historialEstadoRepository;

    @Autowired
    private ClienteService clienteService;
    @Autowired
    private TecnicoService tecnicoService;
    @Autowired
    private SolicitudService solicitudService;
    @Autowired
    private DashboardService dashboardService;
    @Autowired
    private ObservadorAuditoria observadorAuditoria;
    @Autowired
    private ObservadorNotificacionCliente observadorNotificacionCliente;
    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    @DisplayName("01. Flyway carga datos reproducibles: 12 clientes (>=4 corp), 6 técnicos (1 inactivo), 60 solicitudes en 6 estados e historiales coherentes")
    void verificarDatosInicialesFlyway() {
        var clientes = clienteRepository.findAll();
        var tecnicos = tecnicoRepository.findAll();
        var solicitudes = solicitudRepository.findAll();

        assertThat(clientes).hasSize(12);
        long corporativos = clientes.stream().filter(c -> c.getTipo() == TipoCliente.CORPORATIVO).count();
        assertThat(corporativos).isGreaterThanOrEqualTo(4);

        assertThat(tecnicos).hasSize(6);
        long inactivos = tecnicos.stream().filter(t -> !t.isActivo()).count();
        assertThat(inactivos).isEqualTo(1);
        assertThat(tecnicos.stream().map(t -> t.getEspecialidad()).distinct())
                .containsExactlyInAnyOrder(
                        EspecialidadTecnico.SOFTWARE,
                        EspecialidadTecnico.HARDWARE,
                        EspecialidadTecnico.AMBAS
                );

        assertThat(solicitudes).hasSize(60);
        for (EstadoSolicitud estado : EstadoSolicitud.values()) {
            assertThat(solicitudRepository.countByEstado(estado)).isEqualTo(10L);
        }

        // Verificar que las 60 solicitudes tienen historial coherente cuyo último estado coincide con el actual
        for (var sol : solicitudes) {
            List<HistorialEstadoDto> hist = solicitudService.obtenerHistorial(sol.getId());
            assertThat(hist).isNotEmpty();
            assertThat(hist.getLast().estadoNuevo()).isEqualTo(sol.getEstado());
        }
    }

    @Test
    @Order(2)
    @DisplayName("02. Validación de documento duplicado y restricción de eliminación de clientes/técnicos vinculados")
    void validarDuplicidadYEliminacionRestringida() {
        ClienteFormDto duplicado = new ClienteFormDto(
                "Empresa Clon",
                "20512345601", // Ya existe en seed
                "clon@empresa.pe",
                TipoCliente.CORPORATIVO
        );
        assertThatThrownBy(() -> clienteService.crear(duplicado))
                .isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("20512345601");

        // Cliente 1 y Técnico 1 tienen solicitudes vinculadas -> rechazo de eliminación
        assertThatThrownBy(() -> clienteService.eliminar(1L))
                .isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("solicitudes vinculadas");

        assertThatThrownBy(() -> tecnicoService.eliminar(1L))
                .isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("solicitudes vinculadas");
    }

    @Test
    @Order(3)
    @DisplayName("03. Asignación incompatible o a técnico inactivo rechazada; EN_ESPERA conserva técnico; terminales bloquean edición/eliminación")
    void validarAsignacionIncompatibleInactivoYReglasEstado() {
        // Registrar solicitud HARDWARE para cliente corporativo #1 (6 equipos, CRÍTICA => S/ 554.50)
        SolicitudDto creada = solicitudService.registrar(new SolicitudCrearDto(
                1L, TipoServicio.HARDWARE, 6, Prioridad.CRITICA, "Prueba de reglas de asignación"
        ));
        assertThat(creada.estado()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(creada.version()).isEqualTo(0L);
        assertThat(creada.costoTotal()).isEqualByComparingTo("554.50");

        // Técnico 6 está INACTIVO -> rechazo
        assertThatThrownBy(() -> solicitudService.cambiarEstado(
                creada.id(),
                new CambioEstadoDto(EstadoSolicitud.ASIGNADA, creada.version(), 6L, null)
        )).isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("inactivo");

        // Técnico 1 es solo SOFTWARE -> incompatible con HARDWARE -> rechazo
        assertThatThrownBy(() -> solicitudService.cambiarEstado(
                creada.id(),
                new CambioEstadoDto(EstadoSolicitud.ASIGNADA, creada.version(), 1L, null)
        )).isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("no es compatible");

        // Técnico 2 es HARDWARE activo -> éxito
        SolicitudDto asignada = solicitudService.cambiarEstado(
                creada.id(),
                new CambioEstadoDto(EstadoSolicitud.ASIGNADA, creada.version(), 2L, null)
        );
        assertThat(asignada.estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(asignada.tecnicoId()).isEqualTo(2L);
        assertThat(asignada.version()).isEqualTo(1L);

        // Iniciar atención -> En espera (conserva técnico 2) -> Reanudar -> Resolver
        SolicitudDto enAtencion = solicitudService.cambiarEstado(
                creada.id(), new CambioEstadoDto(EstadoSolicitud.EN_ATENCION, asignada.version(), null, null));
        SolicitudDto enEspera = solicitudService.cambiarEstado(
                creada.id(), new CambioEstadoDto(EstadoSolicitud.EN_ESPERA, enAtencion.version(), null, "Esperando SSD"));
        assertThat(enEspera.tecnicoId()).isEqualTo(2L);

        SolicitudDto reanudada = solicitudService.cambiarEstado(
                creada.id(), new CambioEstadoDto(EstadoSolicitud.EN_ATENCION, enEspera.version(), null, "SSD recibido"));
        SolicitudDto resuelta = solicitudService.cambiarEstado(
                creada.id(), new CambioEstadoDto(EstadoSolicitud.RESUELTA, reanudada.version(), null, "SSD instalado y verificado"));
        assertThat(resuelta.estado()).isEqualTo(EstadoSolicitud.RESUELTA);

        // Solicitud RESUELTA no se puede editar ni eliminar
        SolicitudEditarDto editDto = new SolicitudEditarDto();
        editDto.setTipoServicio(TipoServicio.HARDWARE);
        editDto.setCantidadEquipos(2);
        editDto.setPrioridad(Prioridad.NORMAL);
        editDto.setVersion(resuelta.version());
        assertThatThrownBy(() -> solicitudService.editar(resuelta.id(), editDto))
                .isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("no pueden ser editadas");

        assertThatThrownBy(() -> solicitudService.eliminar(resuelta.id()))
                .isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("no pueden ser eliminadas");
    }

    @Test
    @Order(4)
    @DisplayName("04. Rollback transaccional: fallo al guardar historial revierte el estado en BD y no emite eventos Observer")
    void rollbackAnteErrorDePersistenciaEnHistorial() {
        SolicitudDto nueva = solicitudService.registrar(new SolicitudCrearDto(
                6L, TipoServicio.SOFTWARE, 2, Prioridad.NORMAL, "Prueba rollback"
        ));
        int auditoriaAntes = observadorAuditoria.getRegistrosAuditoria().size();
        int notifAntes = observadorNotificacionCliente.getEventosNotificados().size();
        int historialAntes = solicitudService.obtenerHistorial(nueva.id()).size();

        try {
            // Simular error de persistencia al insertar el nuevo registro de historial
            doThrow(new DataIntegrityViolationException("Fallo simulado de BD al persistir historial"))
                    .when(historialEstadoRepository).saveAndFlush(any(HistorialEstado.class));

            assertThatThrownBy(() -> solicitudService.cambiarEstado(
                    nueva.id(),
                    new CambioEstadoDto(EstadoSolicitud.ASIGNADA, nueva.version(), 1L, "Asignación fallida")
            )).isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            reset(historialEstadoRepository);
        }

        // Comprobar rollback completo en PostgreSQL: estado, técnico y versión intactos, sin historial nuevo
        SolicitudDto recargada = solicitudService.buscarPorId(nueva.id());
        assertThat(recargada.estado()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(recargada.tecnicoId()).isNull();
        assertThat(recargada.version()).isEqualTo(0L);
        assertThat(solicitudService.obtenerHistorial(nueva.id())).hasSize(historialAntes);

        // Ningún evento Observer (ni notificación ni auditoría) se disparó tras el rollback
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(auditoriaAntes);
        assertThat(observadorNotificacionCliente.getEventosNotificados()).hasSize(notifAntes);
    }

    @Test
    @Order(5)
    @DisplayName("05. Control de concurrencia optimista (@Version): el segundo cambio con versión obsoleta es rechazado")
    void rechazarVersionObsoletaEnConcurrencia() {
        SolicitudDto inicial = solicitudService.registrar(new SolicitudCrearDto(
                7L, TipoServicio.SOFTWARE, 3, Prioridad.URGENTE, "Prueba versión optimista"
        ));
        Long versionInicial = inicial.version();

        // Operación A confirma con versión inicial -> avanza versión
        SolicitudDto trasOperacionA = solicitudService.cambiarEstado(
                inicial.id(),
                new CambioEstadoDto(EstadoSolicitud.ASIGNADA, versionInicial, 1L, null)
        );
        assertThat(trasOperacionA.version()).isGreaterThan(versionInicial);

        // Operación B llega con la misma versión inicial obsoleta -> rechazada (409)
        assertThatThrownBy(() -> solicitudService.cambiarEstado(
                inicial.id(),
                new CambioEstadoDto(EstadoSolicitud.CANCELADA, versionInicial, null, "Cancelación concurrente obsoleta")
        )).isInstanceOf(ConflictoNegocioException.class)
                .hasMessageContaining("Versión enviada: " + versionInicial);

        // La solicitud permanece en el estado confirmado por Operación A
        assertThat(solicitudService.buscarPorId(inicial.id()).estado()).isEqualTo(EstadoSolicitud.ASIGNADA);
    }

    @Test
    @Order(6)
    @DisplayName("06. Filtros combinables (fechas inclusive), paginación de 10 registros, orden descendente y dashboard dinámico")
    void verificarFiltrosPaginacionYDashboardDinamico() {
        // Paginación de 10 registros ordenada por fechaRegistro DESC
        Page<SolicitudDto> pagina0 = solicitudService.buscarPaginado(new FiltroSolicitudDto(), 0, 10);
        assertThat(pagina0.getContent()).hasSize(10);
        for (int i = 0; i < pagina0.getContent().size() - 1; i++) {
            assertThat(pagina0.getContent().get(i).fechaRegistro())
                    .isAfterOrEqualTo(pagina0.getContent().get(i + 1).fechaRegistro());
        }

        // Filtro combinado: estado=RESUELTA + rango de fechas inclusive
        FiltroSolicitudDto filtro = new FiltroSolicitudDto();
        filtro.setEstado(EstadoSolicitud.RESUELTA);
        filtro.setFechaDesde(LocalDate.of(2026, 10, 1));
        filtro.setFechaHasta(LocalDate.of(2026, 12, 31));
        Page<SolicitudDto> filtradas = solicitudService.buscarPaginado(filtro, 0, 10);
        assertThat(filtradas.getContent()).isNotEmpty();
        assertThat(filtradas.getContent()).allMatch(s -> s.estado() == EstadoSolicitud.RESUELTA);

        // Dashboard dinámico recalculado tras registrar una nueva solicitud crítica
        DashboardDto antes = dashboardService.obtenerIndicadores();
        SolicitudDto nuevaCritica = solicitudService.registrar(new SolicitudCrearDto(
                2L, TipoServicio.HARDWARE, 4, Prioridad.CRITICA, "Incidente crítico dashboard"
        ));
        DashboardDto despues = dashboardService.obtenerIndicadores();

        assertThat(despues.totalSolicitudes()).isEqualTo(antes.totalSolicitudes() + 1);
        assertThat(despues.urgentesYCriticasAbiertas()).isEqualTo(antes.urgentesYCriticasAbiertas() + 1);
        assertThat(despues.distribucionPorEstado().get(EstadoSolicitud.REGISTRADA))
                .isEqualTo(antes.distribucionPorEstado().get(EstadoSolicitud.REGISTRADA) + 1);
        assertThat(despues.ingresosResueltas()).isEqualByComparingTo(antes.ingresosResueltas());

        // Limpiar/avanzar a RESUELTA y verificar que ingresosResueltas aumentan exactamente en su costoTotal
        SolicitudDto s1 = solicitudService.cambiarEstado(nuevaCritica.id(),
                new CambioEstadoDto(EstadoSolicitud.ASIGNADA, nuevaCritica.version(), 2L, null));
        SolicitudDto s2 = solicitudService.cambiarEstado(nuevaCritica.id(),
                new CambioEstadoDto(EstadoSolicitud.EN_ATENCION, s1.version(), null, null));
        solicitudService.cambiarEstado(nuevaCritica.id(),
                new CambioEstadoDto(EstadoSolicitud.RESUELTA, s2.version(), null, "Resuelto para validar dashboard"));

        DashboardDto trasResolver = dashboardService.obtenerIndicadores();
        BigDecimal esperado = antes.ingresosResueltas().add(nuevaCritica.costoTotal());
        assertThat(trasResolver.ingresosResueltas()).isEqualByComparingTo(esperado);
        assertThat(trasResolver.urgentesYCriticasAbiertas()).isEqualTo(antes.urgentesYCriticasAbiertas());
    }

    @Test
    @Order(7)
    @DisplayName("07. Vistas MVC Thymeleaf renderizan correctamente (Dashboard, Solicitudes, Clientes, Técnicos)")
    void vistasMvcRenderizanCorrectamente() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Dashboard Operativo")));

        mockMvc.perform(get("/solicitudes"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Filtros Combinables")));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Agroexportadora Sol de Ica")));

        mockMvc.perform(get("/tecnicos"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Marcos Antonio Silva")));
    }
}
