package com.upsjb.soporte.ej02_patrones.state;

/**
 * Excepción de dominio lanzada cuando una transición de estado incumple la matriz
 * de estados permitidos o sus precondiciones obligatorias.
 */
public class TransicionNoPermitidaException extends RuntimeException {

    private final String codigo;

    public TransicionNoPermitidaException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
