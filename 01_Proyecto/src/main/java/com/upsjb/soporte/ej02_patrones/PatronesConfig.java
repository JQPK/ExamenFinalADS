package com.upsjb.soporte.ej02_patrones;

import com.upsjb.soporte.ej02_patrones.adapter.Notificador;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorAuditoria;
import com.upsjb.soporte.ej02_patrones.observer.ObservadorNotificacionCliente;
import com.upsjb.soporte.ej02_patrones.observer.PublicadorEventosEstado;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración Spring que registra y conecta el publicador Observer con sus dos
 * suscriptores (notificación vía Adapter y auditoría) para su reutilización en Web y API.
 */
@Configuration
public class PatronesConfig {

    @Bean
    public ObservadorNotificacionCliente observadorNotificacionCliente(Notificador notificador) {
        return new ObservadorNotificacionCliente(notificador);
    }

    @Bean
    public ObservadorAuditoria observadorAuditoria() {
        return new ObservadorAuditoria();
    }

    @Bean
    public PublicadorEventosEstado publicadorEventosEstado(
            ObservadorNotificacionCliente observadorNotificacionCliente,
            ObservadorAuditoria observadorAuditoria
    ) {
        PublicadorEventosEstado publicador = new PublicadorEventosEstado();
        publicador.suscribir(observadorNotificacionCliente);
        publicador.suscribir(observadorAuditoria);
        return publicador;
    }
}
