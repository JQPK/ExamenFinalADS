package com.upsjb.soporte.ej02_patrones.adapter;

import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Patrón Adapter: adapta {@link NotificadorLegacy} (clase legada inmutable)
 * al contrato {@link Notificador} utilizado por la aplicación.
 */
@Component
public class NotificadorLegacyAdapter implements Notificador {

    private final NotificadorLegacy notificadorLegacy;

    public NotificadorLegacyAdapter() {
        this(new NotificadorLegacy());
    }

    public NotificadorLegacyAdapter(NotificadorLegacy notificadorLegacy) {
        this.notificadorLegacy = Objects.requireNonNull(
                notificadorLegacy,
                "La instancia de NotificadorLegacy no puede ser nula."
        );
    }

    @Override
    public void notificar(String destino, String mensaje) {
        notificadorLegacy.enviar(destino, mensaje);
    }
}
