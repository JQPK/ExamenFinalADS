# Ejercicio 1. REFACTORIZACIÓN Y REGLAS DE NEGOCIO

**Puntaje: 5 puntos.**

El siguiente código legado calcula importes sin aplicar correctamente las nuevas reglas corporativas. Analice sus defectos y sustituya su lógica por una solución mantenible, comprobable y extensible.

```java
public class Gestion {
    public double proc(String t, int c, boolean u, boolean corp) {
        double x = 0;
        if (t.equals("SOFTWARE")) {
            x = 60 * c; if (u) x += 30;
            if (c >= 3) x -= x * 0.10;
            System.out.println("Total: " + x);
        }
        if (t.equals("HARDWARE")) {
            x = 100 * c; if (u) x += 30;
            if (c >= 3) x -= x * 0.10;
            System.out.println("Total: " + x);
        }
        if (corp) x -= x * 0.05;
        return x;
    }
}
```

## Nuevas reglas obligatorias

| Regla | Condición |
| --- | --- |
| Tarifa | SOFTWARE: S/ 60; HARDWARE: S/ 100 por equipo. |
| Urgencia | NORMAL: S/ 0; URGENTE: S/ 30; CRÍTICA: S/ 70, por solicitud. |
| Volumen | 1–2 equipos: 0%; 3–5: 10%; 6–10: 15% sobre tarifa por equipos. |
| Cliente corporativo | 5% adicional sobre la tarifa ya descontada, sin incluir urgencia. |
| Cálculo final | Tarifa por equipos → descuento volumen → descuento corporativo → recargo urgencia. Redondear solo el total a 2 decimales, HALF_UP. |
| Validaciones | 1 a 10 equipos; tipo y prioridad válidos, no nulos. Rechazar datos inválidos. |

## Actividades solicitadas

1. Identifique 6 problemas de calidad y relacione al menos 2 con STUPID, justificando su impacto.
2. Refactorice utilizando nombres expresivos, DRY, tipos adecuados para dinero y separación de cálculo, validación y presentación. Devuelva el desglose de importes.
3. Implemente al menos 10 pruebas JUnit: límites 1, 3, 5, 6 y 10; cantidades 0 y 11; tipo inválido; prioridad nula; y combinación corporativa crítica. Incluya valores esperados calculados independientemente.
