package com.upsjb.soporte.ej02_patrones.observer;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Sujeto / Publicador del patrón Observer.
 * Garantiza ausencia de suscriptores duplicados y entrega única por transición aceptada.
 */
public class PublicadorEventosEstado {

    private final Set<ObservadorCambioEstado> suscriptores =
            Collections.synchronizedSet(new LinkedHashSet<>());

    public void suscribir(ObservadorCambioEstado observador) {
        Objects.requireNonNull(observador, "El observador no puede ser nulo.");
        suscriptores.add(observador);
    }

    public void desuscribir(ObservadorCambioEstado observador) {
        suscriptores.remove(observador);
    }

    public void publicar(EventoCambioEstado evento) {
        Objects.requireNonNull(evento, "El evento de cambio de estado no puede ser nulo.");
        Set<ObservadorCambioEstado> copia;
        synchronized (suscriptores) {
            copia = new LinkedHashSet<>(suscriptores);
        }
        for (ObservadorCambioEstado suscriptor : copia) {
            suscriptor.alCambiarEstado(evento);
        }
    }

    public int cantidadSuscriptores() {
        return suscriptores.size();
    }
}
