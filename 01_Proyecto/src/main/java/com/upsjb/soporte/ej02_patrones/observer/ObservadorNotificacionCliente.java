package com.upsjb.soporte.ej02_patrones.observer;

import com.upsjb.soporte.ej02_patrones.adapter.Notificador;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Suscriptor Observer #1: envía notificación al cliente utilizando únicamente
 * la interfaz {@link Notificador} (Adapter), desacoplado de {@code NotificadorLegacy}.
 */
public class ObservadorNotificacionCliente implements ObservadorCambioEstado {

    private final Notificador notificador;
    private final List<EventoCambioEstado> eventosNotificados = new CopyOnWriteArrayList<>();

    public ObservadorNotificacionCliente(Notificador notificador) {
        this.notificador = Objects.requireNonNull(notificador, "El notificador no puede ser nulo.");
    }

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        String mensaje = String.format(
                "Solicitud %s cambió de %s a %s (%s) - Fecha: %s",
                evento.solicitudId(),
                evento.estadoAnterior(),
                evento.estadoNuevo(),
                evento.detalle() != null && !evento.detalle().isBlank() ? evento.detalle() : "Sin detalle",
                evento.fechaCambio()
        );
        notificador.notificar(evento.correoCliente(), mensaje);
        eventosNotificados.add(evento);
    }

    public List<EventoCambioEstado> getEventosNotificados() {
        return Collections.unmodifiableList(eventosNotificados);
    }

    public void limpiarHistorial() {
        eventosNotificados.clear();
    }
}
