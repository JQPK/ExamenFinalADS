package com.upsjb.soporte.ej01_calculo;

import java.math.BigDecimal;

/**
 * Desglose detallado de todos los importes calculados para una solicitud.
 * Los valores intermedios conservan su precisión exacta y únicamente {@code totalFinal}
 * se redondea a 2 decimales con {@link java.math.RoundingMode#HALF_UP}.
 */
public record DesgloseCosto(
        BigDecimal tarifaBase,
        BigDecimal porcentajeDescuentoVolumen,
        BigDecimal descuentoVolumen,
        BigDecimal subtotalConDescuentoVolumen,
        BigDecimal porcentajeDescuentoCorporativo,
        BigDecimal descuentoCorporativo,
        BigDecimal recargoUrgencia,
        BigDecimal totalSinRedondeo,
        BigDecimal totalFinal
) {
}
