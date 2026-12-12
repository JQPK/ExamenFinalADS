package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej03_web.entity.Cliente;
import com.upsjb.soporte.ej03_web.entity.TipoCliente;

import java.time.LocalDateTime;

public record ClienteDto(
        Long id,
        String nombre,
        String documento,
        String correo,
        TipoCliente tipo,
        LocalDateTime fechaCreacion
) {
    public static ClienteDto desdeEntidad(Cliente c) {
        return new ClienteDto(
                c.getId(),
                c.getNombre(),
                c.getDocumento(),
                c.getCorreo(),
                c.getTipo(),
                c.getFechaCreacion()
        );
    }
}
