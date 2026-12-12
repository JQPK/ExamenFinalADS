package com.upsjb.soporte.ej01_calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Componente dedicado a la presentación textual del desglose de costos,
 * desacoplado de la lógica de cálculo para facilitar pruebas y reutilización.
 */
public final class FormateadorDesglose {

    private FormateadorDesglose() {
    }

    public static String formatearResumen(DesgloseCosto desglose) {
        return String.format(
                Locale.US,
                "Tarifa base: S/ %s | Desc. volumen (%s%%): -S/ %s | Desc. corporativo (%s%%): -S/ %s | Recargo urgencia: +S/ %s | Total: S/ %s",
                moneda(desglose.tarifaBase()),
                porcentaje(desglose.porcentajeDescuentoVolumen()),
                moneda(desglose.descuentoVolumen()),
                porcentaje(desglose.porcentajeDescuentoCorporativo()),
                moneda(desglose.descuentoCorporativo()),
                moneda(desglose.recargoUrgencia()),
                moneda(desglose.totalFinal())
        );
    }

    private static String moneda(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String porcentaje(BigDecimal tasa) {
        return tasa.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString();
    }
}
