package com.upsjb.soporte.ej02_patrones.observer;

/**
 * Patrón Observer: contrato que deben implementar los suscriptores interesados
 * en reaccionar a transiciones aceptadas de una solicitud.
 */
public interface ObservadorCambioEstado {

    void alCambiarEstado(EventoCambioEstado evento);
}
