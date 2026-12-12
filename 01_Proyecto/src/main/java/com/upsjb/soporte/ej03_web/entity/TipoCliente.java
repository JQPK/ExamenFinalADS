package com.upsjb.soporte.ej03_web.entity;

public enum TipoCliente {
    REGULAR("Regular"),
    CORPORATIVO("Corporativo");

    private final String etiqueta;

    TipoCliente(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esCorporativo() {
        return this == CORPORATIVO;
    }
}
