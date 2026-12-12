package com.upsjb.soporte.ej01_calculo;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Tipos de servicio soportados con su tarifa base por equipo (en soles).
 */
public enum TipoServicio {

    SOFTWARE(new BigDecimal("60"), "Software"),
    HARDWARE(new BigDecimal("100"), "Hardware");

    private final BigDecimal tarifaPorEquipo;
    private final String etiqueta;

    TipoServicio(BigDecimal tarifaPorEquipo, String etiqueta) {
        this.tarifaPorEquipo = tarifaPorEquipo;
        this.etiqueta = etiqueta;
    }

    public BigDecimal getTarifaPorEquipo() {
        return tarifaPorEquipo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte una cadena de entrada al tipo de servicio correspondiente,
     * rechazando valores nulos, vacíos o desconocidos.
     */
    public static TipoServicio desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionNegocioException(
                    "TIPO_SERVICIO_INVALIDO",
                    "El tipo de servicio es obligatorio y debe ser SOFTWARE o HARDWARE."
            );
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        for (TipoServicio tipo : values()) {
            if (tipo.name().equals(normalizado)) {
                return tipo;
            }
        }
        throw new ValidacionNegocioException(
                "TIPO_SERVICIO_INVALIDO",
                "Tipo de servicio no válido: '" + valor + "'. Valores permitidos: SOFTWARE, HARDWARE."
        );
    }
}
