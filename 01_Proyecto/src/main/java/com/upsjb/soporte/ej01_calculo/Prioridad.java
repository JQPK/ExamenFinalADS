package com.upsjb.soporte.ej01_calculo;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Niveles de prioridad de una solicitud con su recargo fijo por solicitud (en soles).
 */
public enum Prioridad {

    NORMAL(BigDecimal.ZERO, "Normal"),
    URGENTE(new BigDecimal("30"), "Urgente"),
    CRITICA(new BigDecimal("70"), "Crítica");

    private final BigDecimal recargo;
    private final String etiqueta;

    Prioridad(BigDecimal recargo, String etiqueta) {
        this.recargo = recargo;
        this.etiqueta = etiqueta;
    }

    public BigDecimal getRecargo() {
        return recargo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Convierte una cadena de entrada a una prioridad válida (admite "CRÍTICA" o "CRITICA").
     */
    public static Prioridad desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionNegocioException(
                    "PRIORIDAD_INVALIDA",
                    "La prioridad es obligatoria y debe ser NORMAL, URGENTE o CRITICA."
            );
        }
        String sinTildes = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT);
        for (Prioridad prioridad : values()) {
            if (prioridad.name().equals(sinTildes)) {
                return prioridad;
            }
        }
        throw new ValidacionNegocioException(
                "PRIORIDAD_INVALIDA",
                "Prioridad no válida: '" + valor + "'. Valores permitidos: NORMAL, URGENTE, CRITICA."
        );
    }
}
