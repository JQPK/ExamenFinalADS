# Ejercicio 3. SISTEMA WEB Y PERSISTENCIA TRANSACCIONAL HOSTEADO

**Puntaje: 5 puntos.**

Construya una aplicación web que integre el cálculo y los patrones anteriores. Los datos deben persistir en MySQL o PostgreSQL; la interfaz no puede reemplazar las validaciones del servidor.

## Modelo mínimo de datos

| Entidad | Atributos mínimos |
| --- | --- |
| Cliente | ID, nombre, documento único, correo, tipo (regular/corporativo). |
| Técnico | ID, nombre, especialidad (software/hardware/ambas), activo. |
| Solicitud | ID, código único, cliente, técnico opcional, tipo, equipos, prioridad, costo total, estado, fecha de registro, versión. |
| HistorialEstado | ID, solicitud, estado anterior, estado nuevo, detalle, fecha de cambio. |

## Requerimientos funcionales y técnicos

1. Implemente CRUD de clientes y técnicos, con validación de documento único y eliminación restringida cuando existan solicitudes vinculadas. Registre, consulte y gestione solicitudes con las reglas de las preguntas 01 y 02.
2. Implemente arquitectura Controller–Service–Repository–Entity, vistas Thymeleaf y relaciones JPA. Use DTO o formularios específicos; el costo, la versión y el estado inicial no se podrán alterar arbitrariamente desde la interfaz.
3. Aplique asignación solo a técnicos activos y compatibles con el servicio. Una solicitud en espera conserva su técnico. Una solicitud resuelta o cancelada no podrá ser editada ni eliminada.
4. Persista cada cambio de estado e historial en una misma transacción. Ante un error de persistencia, ambos deben revertirse. Controle actualizaciones concurrentes mediante versión optimista; el segundo cambio basado en una versión obsoleta debe rechazarse.
5. Implemente filtros combinables por estado, prioridad, técnico, cliente y rango de fechas (días inclusive). Incluya paginación de 10 registros y orden por fecha descendente. Utilice al menos 4 Query Methods reales.
6. Construya un dashboard dinámico: total de solicitudes, distribución por estado, urgentes/críticas abiertas (no terminales), ingresos de solicitudes resueltas y carga por técnico (asignadas, en atención y en espera).

## Datos y pruebas obligatorios

Incluya datos ficticios reproducibles: 12 clientes (al menos 4 corporativos), 6 técnicos (uno inactivo y especialidades variadas), 60 solicitudes distribuidas en los seis estados y sus historiales coherentes. Demuestre filtros combinados, asignación incompatible, duplicidad, rollback y rechazo de versión obsoleta. No utilice cifras fijas en el dashboard.

## Rúbrica de evaluación

| Criterio verificable | Pts. |
| --- | --- |
| Entidades, relaciones, restricciones y datos de prueba | 1.00 |
| Arquitectura MVC/JPA, CRUD y reglas de negocio | 1.25 |
| Transacciones, historial y concurrencia | 1.25 |
| Query Methods, filtros y paginación | 0.75 |
| Interfaz Thymeleaf y dashboard dinámico | 0.75 |
| TOTAL | 5.00 |
