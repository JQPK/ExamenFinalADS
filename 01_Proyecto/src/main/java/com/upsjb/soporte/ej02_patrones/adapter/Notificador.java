package com.upsjb.soporte.ej02_patrones.adapter;

/**
 * Contrato propio de notificación del sistema.
 * Permite desacoplar el flujo de negocio de la implementación concreta del proveedor.
 */
public interface Notificador {

    void notificar(String destino, String mensaje);
}
