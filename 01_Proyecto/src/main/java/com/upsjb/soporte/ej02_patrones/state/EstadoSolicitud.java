package com.upsjb.soporte.ej02_patrones.state;

/**
 * Estados del ciclo de vida de una solicitud de soporte técnico.
 */
public enum EstadoSolicitud {

    REGISTRADA("Registrada", false),
    ASIGNADA("Asignada", false),
    EN_ATENCION("En atención", false),
    EN_ESPERA("En espera", false),
    RESUELTA("Resuelta", true),
    CANCELADA("Cancelada", true);

    private final String etiqueta;
    private final boolean terminal;

    EstadoSolicitud(String etiqueta, boolean terminal) {
        this.etiqueta = etiqueta;
        this.terminal = terminal;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esTerminal() {
        return terminal;
    }
}
