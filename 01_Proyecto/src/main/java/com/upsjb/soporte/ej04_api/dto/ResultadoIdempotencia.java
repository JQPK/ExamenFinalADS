package com.upsjb.soporte.ej04_api.dto;

import com.upsjb.soporte.ej03_web.dto.SolicitudDto;

public record ResultadoIdempotencia(
        SolicitudDto solicitud,
        boolean creada
) {
}
