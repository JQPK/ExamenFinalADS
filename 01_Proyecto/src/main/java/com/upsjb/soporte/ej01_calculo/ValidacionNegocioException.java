package com.upsjb.soporte.ej01_calculo;

/**
 * Excepción de dominio lanzada cuando los datos de entrada incumplen reglas de validación.
 */
public class ValidacionNegocioException extends RuntimeException {

    private final String codigo;

    public ValidacionNegocioException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
