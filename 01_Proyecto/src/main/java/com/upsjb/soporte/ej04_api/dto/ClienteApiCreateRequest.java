package com.upsjb.soporte.ej04_api.dto;

import com.upsjb.soporte.ej03_web.entity.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteApiCreateRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio.")
        @Size(max = 120, message = "El nombre no debe exceder 120 caracteres.")
        String nombre,

        @NotBlank(message = "El documento del cliente es obligatorio.")
        @Size(min = 8, max = 20, message = "El documento debe tener entre 8 y 20 caracteres.")
        String documento,

        @NotBlank(message = "El correo electrónico es obligatorio.")
        @Email(message = "Debe proporcionar un correo electrónico válido.")
        @Size(max = 120, message = "El correo no debe exceder 120 caracteres.")
        String correo,

        @NotNull(message = "El tipo de cliente es obligatorio (REGULAR o CORPORATIVO).")
        TipoCliente tipo
) {
}
