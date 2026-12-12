# Ejercicio 2. PATRONES DE DISEÑO Y FLUJO DE ATENCIÓN

**Puntaje: 5 puntos.**

La empresa dispone de un notificador legado que no puede modificarse. Debe integrarlo mediante un contrato propio y controlar el ciclo de vida de cada solicitud sin concentrar todas las reglas en un controlador.

```java
public class NotificadorLegacy {
    public void enviar(String destino, String texto) {
        System.out.println(destino + ": " + texto);
    }
}
```

## Matriz de transiciones permitidas

| Estado actual | Destino permitido | Condición adicional |
| --- | --- | --- |
| REGISTRADA | ASIGNADA / CANCELADA | Asignación: técnico obligatorio; cancelación: motivo obligatorio. |
| ASIGNADA | EN_ATENCION / CANCELADA | Inicio: técnico asignado; cancelación: motivo obligatorio. |
| EN_ATENCION | RESUELTA / EN_ESPERA | Resolución: diagnóstico obligatorio; espera: motivo obligatorio. |
| EN_ESPERA | EN_ATENCION | Debe registrar observación de reanudación. |
| RESUELTA / CANCELADA | Ninguno | Estados terminales; no se admite repetir el estado. |

## Actividades solicitadas

1. Implemente Adapter para integrar NotificadorLegacy sin alterar su código. Use una interfaz propia y permita sustituir la implementación sin modificar el servicio.
2. Implemente State mediante estados concretos y un contexto. Las transiciones y sus condiciones deben estar encapsuladas; no basta un enum con un switch centralizado.
3. Implemente Observer con dos suscriptores: notificación simulada al cliente mediante el Adapter y registro de auditoría. Emita un evento por transición aceptada, con ID, estado anterior/nuevo y fecha. Los eventos no deben duplicarse.
4. Integre el cálculo de la pregunta 01. Elabore un diagrama UML de clases y un diagrama de secuencia de una transición válida y justifique los patrones seleccionados.
5. Demuestre al menos 8 pruebas: flujo completo, espera y reanudación, cancelación válida, resolución sin diagnóstico, asignación sin técnico, salto inválido, repetición y estado terminal. Verifique que no se emitan eventos en rechazos.
