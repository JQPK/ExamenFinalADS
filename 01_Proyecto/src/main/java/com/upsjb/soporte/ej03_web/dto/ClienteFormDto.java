package com.upsjb.soporte.ej03_web.dto;

import com.upsjb.soporte.ej03_web.entity.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClienteFormDto {

    @NotBlank(message = "El nombre del cliente es obligatorio.")
    @Size(max = 120, message = "El nombre no debe exceder 120 caracteres.")
    private String nombre;

    @NotBlank(message = "El número de documento es obligatorio.")
    @Size(min = 8, max = 20, message = "El documento debe tener entre 8 y 20 caracteres.")
    private String documento;

    @NotBlank(message = "El correo electrónico es obligatorio.")
    @Email(message = "Debe ingresar un correo electrónico válido.")
    @Size(max = 120, message = "El correo no debe exceder 120 caracteres.")
    private String correo;

    @NotNull(message = "El tipo de cliente es obligatorio.")
    private TipoCliente tipo = TipoCliente.REGULAR;

    public ClienteFormDto() {
    }

    public ClienteFormDto(String nombre, String documento, String correo, TipoCliente tipo) {
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public TipoCliente getTipo() {
        return tipo;
    }

    public void setTipo(TipoCliente tipo) {
        this.tipo = tipo;
    }
}
