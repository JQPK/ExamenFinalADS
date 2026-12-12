package com.upsjb.soporte.ej02_patrones.adapter;

public class NotificadorLegacy {
    public void enviar(String destino, String texto) {
        System.out.println(destino + ": " + texto);
    }
}
