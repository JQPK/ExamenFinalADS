package com.upsjb.soporte.ej02_patrones.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Suscriptor Observer #2: registra una entrada de auditoría por cada transición aceptada.
 */
public class ObservadorAuditoria implements ObservadorCambioEstado {

    private static final Logger log = LoggerFactory.getLogger(ObservadorAuditoria.class);

    private final List<EventoCambioEstado> registrosAuditoria = new CopyOnWriteArrayList<>();

    @Override
    public void alCambiarEstado(EventoCambioEstado evento) {
        registrosAuditoria.add(evento);
        log.info("[AUDITORIA] solicitud={} | {} -> {} | detalle='{}' | fecha={}",
                evento.solicitudId(),
                evento.estadoAnterior(),
                evento.estadoNuevo(),
                evento.detalle(),
                evento.fechaCambio());
    }

    public List<EventoCambioEstado> getRegistrosAuditoria() {
        return Collections.unmodifiableList(registrosAuditoria);
    }

    public void limpiarRegistros() {
        registrosAuditoria.clear();
    }
}
