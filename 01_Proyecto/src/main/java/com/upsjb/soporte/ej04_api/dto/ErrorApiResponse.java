package com.upsjb.soporte.ej04_api.dto;

import java.time.LocalDateTime;

/**
 * Respuesta estandarizada para todos los errores HTTP de la API REST (400, 404, 409, 500).
 */
public record ErrorApiResponse(
        String codigo,
        String mensaje,
        LocalDateTime fecha
) {
    public static ErrorApiResponse of(String codigo, String mensaje) {
        return new ErrorApiResponse(codigo, mensaje, LocalDateTime.now());
    }
}
