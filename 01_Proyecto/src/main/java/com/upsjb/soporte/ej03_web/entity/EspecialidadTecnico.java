package com.upsjb.soporte.ej03_web.entity;

import com.upsjb.soporte.ej01_calculo.TipoServicio;

public enum EspecialidadTecnico {
    SOFTWARE("Software"),
    HARDWARE("Hardware"),
    AMBAS("Software y Hardware");

    private final String etiqueta;

    EspecialidadTecnico(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esCompatibleCon(TipoServicio tipoServicio) {
        if (tipoServicio == null) {
            return false;
        }
        return this == AMBAS || this.name().equals(tipoServicio.name());
    }
}
