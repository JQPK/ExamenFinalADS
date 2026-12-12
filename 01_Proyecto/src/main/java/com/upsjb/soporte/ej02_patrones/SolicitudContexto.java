package com.upsjb.soporte.ej02_patrones;

import com.upsjb.soporte.ej01_calculo.CalculadoraCostoServicio;
import com.upsjb.soporte.ej01_calculo.DesgloseCosto;
import com.upsjb.soporte.ej01_calculo.SolicitudCalculo;
import com.upsjb.soporte.ej02_patrones.observer.EventoCambioEstado;
import com.upsjb.soporte.ej02_patrones.observer.PublicadorEventosEstado;
import com.upsjb.soporte.ej02_patrones.state.EstadoRegistrada;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitud;
import com.upsjb.soporte.ej02_patrones.state.EstadoSolicitudState;
import com.upsjb.soporte.ej02_patrones.state.FabricaEstadoSolicitud;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Contexto del patrón State que integra:
 * <ul>
 *     <li>El cálculo de costos del Ejercicio 01 ({@link CalculadoraCostoServicio}).</li>
 *     <li>Las reglas de transición encapsuladas en los seis estados concretos ({@link EstadoSolicitudState}).</li>
 *     <li>La emisión de un único evento por transición aceptada mediante {@link PublicadorEventosEstado}.</li>
 * </ul>
 */
public class SolicitudContexto {

    private final String solicitudId;
    private final String correoCliente;
    private final SolicitudCalculo datosCalculo;
    private final DesgloseCosto desgloseCosto;
    private final PublicadorEventosEstado publicador;
    private final Clock reloj;

    private EstadoSolicitudState estadoActual;
    private String tecnicoAsignado;
    private String diagnostico;
    private String motivoCancelacion;

    public SolicitudContexto(
            String solicitudId,
            String correoCliente,
            SolicitudCalculo datosCalculo,
            CalculadoraCostoServicio calculadora,
            PublicadorEventosEstado publicador
    ) {
        this(solicitudId, correoCliente, datosCalculo, calculadora, publicador, Clock.systemDefaultZone());
    }

    public SolicitudContexto(
            String solicitudId,
            String correoCliente,
            SolicitudCalculo datosCalculo,
            CalculadoraCostoServicio calculadora,
            PublicadorEventosEstado publicador,
            Clock reloj
    ) {
        if (solicitudId == null || solicitudId.isBlank()) {
            throw new IllegalArgumentException("El identificador de la solicitud es obligatorio.");
        }
        if (correoCliente == null || correoCliente.isBlank()) {
            throw new IllegalArgumentException("El correo del cliente es obligatorio.");
        }
        this.solicitudId = solicitudId;
        this.correoCliente = correoCliente;
        this.datosCalculo = Objects.requireNonNull(datosCalculo, "Los datos de cálculo son obligatorios.");
        this.desgloseCosto = Objects.requireNonNull(calculadora, "La calculadora es obligatoria.")
                .calcular(datosCalculo);
        this.publicador = publicador;
        this.reloj = Objects.requireNonNull(reloj, "El reloj no puede ser nulo.");
        this.estadoActual = new EstadoRegistrada();
    }

    private SolicitudContexto(
            String solicitudId,
            String correoCliente,
            SolicitudCalculo datosCalculo,
            DesgloseCosto desgloseCosto,
            EstadoSolicitud estadoActual,
            String tecnicoAsignado,
            PublicadorEventosEstado publicador
    ) {
        this.solicitudId = solicitudId;
        this.correoCliente = correoCliente;
        this.datosCalculo = datosCalculo;
        this.desgloseCosto = desgloseCosto;
        this.estadoActual = FabricaEstadoSolicitud.crear(estadoActual);
        this.tecnicoAsignado = tecnicoAsignado;
        this.publicador = publicador;
        this.reloj = Clock.systemDefaultZone();
    }

    /**
     * Reconstruye un contexto desde una entidad persistida (usado en los Ejercicios 03 y 04),
     * permitiendo validar transiciones con las mismas clases State sin duplicar lógica.
     * Si {@code publicador} es nulo, el evento retornado puede publicarse diferidamente tras commit.
     */
    public static SolicitudContexto reconstruir(
            String solicitudId,
            String correoCliente,
            SolicitudCalculo datosCalculo,
            DesgloseCosto desgloseCosto,
            EstadoSolicitud estadoActual,
            String tecnicoAsignado,
            PublicadorEventosEstado publicador
    ) {
        return new SolicitudContexto(
                solicitudId,
                correoCliente,
                datosCalculo,
                desgloseCosto,
                estadoActual,
                tecnicoAsignado,
                publicador
        );
    }

    public EventoCambioEstado asignar(String tecnico) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.asignar(this, tecnico);
        return confirmarTransicion(anterior, siguiente, "Asignado a técnico: " + tecnico.trim());
    }

    public EventoCambioEstado iniciarAtencion() {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.iniciarAtencion(this);
        return confirmarTransicion(anterior, siguiente, "Atención iniciada por técnico: " + tecnicoAsignado);
    }

    public EventoCambioEstado ponerEnEspera(String motivo) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.ponerEnEspera(this, motivo);
        return confirmarTransicion(anterior, siguiente, "En espera: " + motivo.trim());
    }

    public EventoCambioEstado reanudarAtencion(String observacionReanudacion) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.reanudarAtencion(this, observacionReanudacion);
        return confirmarTransicion(anterior, siguiente, "Reanudación: " + observacionReanudacion.trim());
    }

    public EventoCambioEstado resolver(String diagnostico) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.resolver(this, diagnostico);
        return confirmarTransicion(anterior, siguiente, "Diagnóstico: " + diagnostico.trim());
    }

    public EventoCambioEstado cancelar(String motivo) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.cancelar(this, motivo);
        return confirmarTransicion(anterior, siguiente, "Cancelación: " + motivo.trim());
    }

    /**
     * Ejecuta una transición hacia un estado destino delegando polimórficamente al estado concreto actual.
     */
    public EventoCambioEstado transicionarA(EstadoSolicitud destino, String tecnico, String detalle) {
        EstadoSolicitud anterior = estadoActual.getEstado();
        EstadoSolicitudState siguiente = estadoActual.transicionarA(this, destino, tecnico, detalle);
        String detalleNormalizado = construirDetalle(destino, tecnico, detalle);
        return confirmarTransicion(anterior, siguiente, detalleNormalizado);
    }

    private EventoCambioEstado confirmarTransicion(
            EstadoSolicitud anterior,
            EstadoSolicitudState siguiente,
            String detalle
    ) {
        this.estadoActual = siguiente;
        EventoCambioEstado evento = new EventoCambioEstado(
                solicitudId,
                correoCliente,
                anterior,
                siguiente.getEstado(),
                detalle,
                LocalDateTime.now(reloj)
        );
        if (publicador != null) {
            publicador.publicar(evento);
        }
        return evento;
    }

    private String construirDetalle(EstadoSolicitud destino, String tecnico, String detalle) {
        if (detalle != null && !detalle.isBlank()) {
            return detalle.trim();
        }
        if (destino == EstadoSolicitud.ASIGNADA && tecnico != null && !tecnico.isBlank()) {
            return "Asignado a técnico: " + tecnico.trim();
        }
        if (destino == EstadoSolicitud.EN_ATENCION && tecnicoAsignado != null) {
            return "Atención iniciada por técnico: " + tecnicoAsignado;
        }
        return "Cambio de estado a " + destino.getEtiqueta();
    }

    public void establecerTecnicoInterno(String tecnico) {
        this.tecnicoAsignado = tecnico;
    }

    public void establecerDiagnosticoInterno(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public void establecerMotivoCancelacionInterno(String motivoCancelacion) {
        this.motivoCancelacion = motivoCancelacion;
    }

    public String getSolicitudId() {
        return solicitudId;
    }

    public String getCorreoCliente() {
        return correoCliente;
    }

    public SolicitudCalculo getDatosCalculo() {
        return datosCalculo;
    }

    public DesgloseCosto getDesgloseCosto() {
        return desgloseCosto;
    }

    public EstadoSolicitud getEstadoActual() {
        return estadoActual.getEstado();
    }

    public EstadoSolicitudState getEstadoState() {
        return estadoActual;
    }

    public String getTecnicoAsignado() {
        return tecnicoAsignado;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getMotivoCancelacion() {
        return motivoCancelacion;
    }
}
