package com.upsjb.soporte.ej02_patrones;

import com.upsjb.soporte.ej01_calculo.CalculadoraCostoServicio;
import com.upsjb.soporte.ej01_calculo.Prioridad;
import com.upsjb.soporte.ej01_calculo.SolicitudCalculo;
import com.upsjb.soporte.ej01_calculo.TipoServicio;
import com.upsjb.soporte.ej02_patrones.adapter.Notificador;
import com.upsjb.soporte.ej02_patrones.adapter.NotificadorLegacy;
import com.upsjb.soporte.ej02_patrones.adapter.NotificadorLegacyAdapter;
import com.upsjb.soporte.ej02_patrones.observer.EventoCambioEstado;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorAuditoria;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorNotificacionCliente;
import com.upsjb.soporte.ej02_patrones.observer.PublicadorEventosEstado;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej02_patrones.state.TransicionNoPermitidaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@DisplayName("Ejercicio 02 - Patrones Adapter, State y Observer integrados con Ejercicio 01")
class FlujoSolicitudPatronesTest {

    private CalculadoraCostoServicio calculadora;
    private NotificadorLegacy notificadorLegacySpy;
    private Notificador notificadorAdapter;
    private ObservadorNotificacionCliente observadorNotificacion;
    private ObservadorAuditoria observadorAuditoria;
    private PublicadorEventosEstado publicador;
    private Clock relojFijo;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraCostoServicio();
        notificadorLegacySpy = Mockito.spy(new NotificadorLegacy());
        notificadorAdapter = new NotificadorLegacyAdapter(notificadorLegacySpy);
        observadorNotificacion = new ObservadorNotificacionCliente(notificadorAdapter);
        observadorAuditoria = new ObservadorAuditoria();
        publicador = new PublicadorEventosEstado();
        publicador.suscribir(observadorNotificacion);
        publicador.suscribir(observadorAuditoria);
        // Suscripción repetida no debe duplicar notificaciones
        publicador.suscribir(observadorAuditoria);
        relojFijo = Clock.fixed(Instant.parse("2026-12-12T15:00:00Z"), ZoneId.of("America/Lima"));
    }

    private SolicitudContexto crearSolicitudDemo() {
        SolicitudCalculo calculo = new SolicitudCalculo(TipoServicio.HARDWARE, 6, Prioridad.CRITICA, true);
        return new SolicitudContexto(
                "SOL-2026-0001",
                "cliente@empresa.pe",
                calculo,
                calculadora,
                publicador,
                relojFijo
        );
    }

    @Test
    @DisplayName("01. Flujo completo: REGISTRADA -> ASIGNADA -> EN_ATENCION -> RESUELTA con cálculo Ej. 01 y 3 eventos")
    void flujoCompletoExitoso() {
        SolicitudContexto solicitud = crearSolicitudDemo();

        // Verifica integración con cálculo del Ejercicio 01
        assertThat(solicitud.getDesgloseCosto().totalFinal()).isEqualTo(new BigDecimal("554.50"));
        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).isEmpty();

        EventoCambioEstado ev1 = solicitud.asignar("Carlos Mendoza");
        EventoCambioEstado ev2 = solicitud.iniciarAtencion();
        EventoCambioEstado ev3 = solicitud.resolver("Cambio de fuente de poder y pruebas OK");

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.RESUELTA);
        assertThat(solicitud.getTecnicoAsignado()).isEqualTo("Carlos Mendoza");
        assertThat(solicitud.getDiagnostico()).isEqualTo("Cambio de fuente de poder y pruebas OK");

        // Exactamente 1 evento por transición aceptada (3 total) en ambos suscriptores
        assertThat(observadorAuditoria.getRegistrosAuditoria()).containsExactly(ev1, ev2, ev3);
        assertThat(observadorNotificacion.getEventosNotificados()).containsExactly(ev1, ev2, ev3);
        assertThat(ev1.estadoAnterior()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(ev1.estadoNuevo()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(ev3.estadoAnterior()).isEqualTo(EstadoSolicitud.EN_ATENCION);
        assertThat(ev3.estadoNuevo()).isEqualTo(EstadoSolicitud.RESUELTA);
        assertThat(ev3.fechaCambio()).isNotNull();

        // Adapter delegó exactamente 3 veces al NotificadorLegacy sin modificarlo
        verify(notificadorLegacySpy, times(3)).enviar(eq("cliente@empresa.pe"), contains("SOL-2026-0001"));
    }

    @Test
    @DisplayName("02. Espera y reanudación con motivo y observación conservando técnico")
    void esperaYReanudacionConservandoTecnico() {
        SolicitudContexto solicitud = crearSolicitudDemo();
        solicitud.asignar("Ana Torres");
        solicitud.iniciarAtencion();

        solicitud.ponerEnEspera("Esperando repuesto de placa madre");
        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.EN_ESPERA);
        assertThat(solicitud.getTecnicoAsignado()).isEqualTo("Ana Torres");

        // Sin observación debe rechazarse y no emitir evento
        assertThatThrownBy(() -> solicitud.reanudarAtencion("   "))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("observación");
        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.EN_ESPERA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(3);

        solicitud.reanudarAtencion("Repuesto recibido, se retoma instalación");
        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.EN_ATENCION);
        assertThat(solicitud.getTecnicoAsignado()).isEqualTo("Ana Torres");
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(4);
        assertThat(observadorNotificacion.getEventosNotificados()).hasSize(4);
    }

    @Test
    @DisplayName("03. Cancelación válida desde REGISTRADA y desde ASIGNADA con motivo obligatorio")
    void cancelacionValidaConMotivo() {
        SolicitudContexto desdeRegistrada = crearSolicitudDemo();
        desdeRegistrada.cancelar("Cliente solicitó anulación por duplicado");
        assertThat(desdeRegistrada.getEstadoActual()).isEqualTo(EstadoSolicitud.CANCELADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(1);

        SolicitudContexto desdeAsignada = crearSolicitudDemo();
        desdeAsignada.asignar("Luis Paredes");
        assertThatThrownBy(() -> desdeAsignada.cancelar(""))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("motivo");
        assertThat(desdeAsignada.getEstadoActual()).isEqualTo(EstadoSolicitud.ASIGNADA);

        desdeAsignada.cancelar("Equipo dado de baja por el cliente");
        assertThat(desdeAsignada.getEstadoActual()).isEqualTo(EstadoSolicitud.CANCELADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(3);
    }

    @Test
    @DisplayName("04. Resolución sin diagnóstico debe rechazarse y no emitir eventos")
    void resolucionSinDiagnosticoRechazadaSinEventos() {
        SolicitudContexto solicitud = crearSolicitudDemo();
        solicitud.asignar("Carlos Mendoza");
        solicitud.iniciarAtencion();
        int eventosAntes = observadorAuditoria.getRegistrosAuditoria().size();

        assertThatThrownBy(() -> solicitud.resolver("   "))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("diagnóstico");

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.EN_ATENCION);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(eventosAntes);
        assertThat(observadorNotificacion.getEventosNotificados()).hasSize(eventosAntes);
    }

    @Test
    @DisplayName("05. Asignación sin técnico debe rechazarse y no emitir eventos")
    void asignacionSinTecnicoRechazadaSinEventos() {
        SolicitudContexto solicitud = crearSolicitudDemo();

        assertThatThrownBy(() -> solicitud.asignar(null))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("técnico");

        assertThatThrownBy(() -> solicitud.asignar("   "))
                .isInstanceOf(TransicionNoPermitidaException.class);

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).isEmpty();
        assertThat(observadorNotificacion.getEventosNotificados()).isEmpty();
        verifyNoInteractions(notificadorLegacySpy);
    }

    @Test
    @DisplayName("06. Salto inválido (REGISTRADA -> RESUELTA) debe rechazarse y no emitir eventos")
    void saltoInvalidoRechazadoSinEventos() {
        SolicitudContexto solicitud = crearSolicitudDemo();

        assertThatThrownBy(() -> solicitud.resolver("Intento de salto"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("Transición no permitida");

        assertThatThrownBy(() -> solicitud.iniciarAtencion())
                .isInstanceOf(TransicionNoPermitidaException.class);

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.REGISTRADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).isEmpty();
        verifyNoInteractions(notificadorLegacySpy);
    }

    @Test
    @DisplayName("07. Repetición del mismo estado debe rechazarse y no emitir eventos")
    void repeticionMismoEstadoRechazadaSinEventos() {
        SolicitudContexto solicitud = crearSolicitudDemo();
        solicitud.asignar("Carlos Mendoza");
        int eventosAntes = observadorAuditoria.getRegistrosAuditoria().size();

        assertThatThrownBy(() -> solicitud.asignar("Otro Técnico"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("repetir el mismo estado");

        assertThatThrownBy(() -> solicitud.transicionarA(EstadoSolicitud.ASIGNADA, "Otro", "Reasignar"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("repetir el mismo estado");

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.ASIGNADA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(eventosAntes);
    }

    @Test
    @DisplayName("08. Transición desde estados terminales (RESUELTA y CANCELADA) debe rechazarse sin eventos")
    void estadoTerminalRechazaTodaTransicionSinEventos() {
        SolicitudContexto resuelta = crearSolicitudDemo();
        resuelta.asignar("Carlos Mendoza");
        resuelta.iniciarAtencion();
        resuelta.resolver("Sistema operativo restaurado");
        int eventosResuelta = observadorAuditoria.getRegistrosAuditoria().size();

        assertThatThrownBy(resuelta::iniciarAtencion)
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("estado terminal RESUELTA");
        assertThatThrownBy(() -> resuelta.cancelar("Tarde"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("estado terminal RESUELTA");
        assertThatThrownBy(() -> resuelta.resolver("Repetir"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("estado terminal RESUELTA");
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(eventosResuelta);

        SolicitudContexto cancelada = crearSolicitudDemo();
        cancelada.cancelar("Anulada por usuario");
        int eventosCancelada = observadorAuditoria.getRegistrosAuditoria().size();

        assertThatThrownBy(() -> cancelada.asignar("Ana Torres"))
                .isInstanceOf(TransicionNoPermitidaException.class)
                .hasMessageContaining("estado terminal CANCELADA");
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(eventosCancelada);
    }

    @Test
    @DisplayName("09. Adapter permite sustituir el proveedor de notificación sin modificar el flujo ni los observadores")
    void adapterPermiteSustituirImplementacionSinModificarServicio() {
        Notificador notificadorAlternativo = Mockito.mock(Notificador.class);
        PublicadorEventosEstado pubAlternativo = new PublicadorEventosEstado();
        pubAlternativo.suscribir(new ObservadorNotificacionCliente(notificadorAlternativo));

        SolicitudContexto solicitud = new SolicitudContexto(
                "SOL-ALT-01",
                "alternativo@cliente.pe",
                new SolicitudCalculo(TipoServicio.SOFTWARE, 3, Prioridad.NORMAL, false),
                calculadora,
                pubAlternativo,
                relojFijo
        );
        solicitud.asignar("Elena Ríos");

        verify(notificadorAlternativo, times(1))
                .notificar(eq("alternativo@cliente.pe"), contains("REGISTRADA a ASIGNADA"));
    }

    @Test
    @DisplayName("10. Transición polimórfica transicionarA respeta exactamente la matriz de estados")
    void transicionPolimorficaRespetaMatriz() {
        SolicitudContexto solicitud = crearSolicitudDemo();

        solicitud.transicionarA(EstadoSolicitud.ASIGNADA, "Ana Torres", "Asignación inicial");
        solicitud.transicionarA(EstadoSolicitud.EN_ATENCION, null, "Inicio de soporte");
        solicitud.transicionarA(EstadoSolicitud.EN_ESPERA, null, "Espera de aprobación");
        solicitud.transicionarA(EstadoSolicitud.EN_ATENCION, null, "Aprobación recibida");
        solicitud.transicionarA(EstadoSolicitud.RESUELTA, null, "Resuelto satisfactoriamente");

        assertThat(solicitud.getEstadoActual()).isEqualTo(EstadoSolicitud.RESUELTA);
        assertThat(observadorAuditoria.getRegistrosAuditoria()).hasSize(5);
        assertThat(observadorNotificacion.getEventosNotificados()).hasSize(5);
    }
}
