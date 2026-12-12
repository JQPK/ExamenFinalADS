# Guía Única de Exposición — Cómo Demostrar los 4 Puntos del Examen Final

Esta guía explica paso a paso **qué abrir, qué ejecutar y qué decir** durante tu sustentación para demostrar claramente al docente que el sistema único (`01_Proyecto/`) cubre al 100% los cuatro ejercicios del examen.

---

## 0. Preparación previa (2 minutos antes de exponer)

1. **Abrir el proyecto en IntelliJ IDEA:** abre únicamente la carpeta `d:\ExamenFinal\01_Proyecto`.
   - Dentro de `src/main/java/com/upsjb/soporte/` verás los 4 paquetes ordenados:
     - `ej01_calculo`
     - `ej02_patrones`
     - `ej03_web`
     - `ej04_api`
2. **Arrancar la aplicación localmente (con PostgreSQL real embebido, sin necesitar Docker):**
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\jbr"
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml spring-boot:run "-Dspring-boot.run.profiles=local"
   ```
   - Deja abierta la pestaña del navegador en `http://localhost:8080/dashboard`.
3. **Tener abierto Postman** con:
   - Colección importada: `04_Pruebas/soporte_tecnico_api.postman_collection.json`
   - Entorno importado: `04_Pruebas/local.postman_environment.json` (o `produccion.postman_environment.json` si ya desplegaste en Render).

---

## PUNTO 1 — Refactorización y Reglas de Negocio (`ej01_calculo`)

### Qué archivos mostrar en IntelliJ
1. `Enunciados_Originales/Ejercicio_01_Refactorizacion.md` (código legado `Gestion.proc`).
2. `01_Proyecto/src/main/java/com/upsjb/soporte/ej01_calculo/`:
   - `TipoServicio.java` y `Prioridad.java` (enumeraciones con tarifas y recargos).
   - `ValidadorCalculoSolicitud.java` (validación 1–10 equipos y no nulos).
   - `CalculadoraCostoServicio.java` (cálculo en `BigDecimal`, sin duplicación, redondeo `HALF_UP` solo en `totalFinal`).
   - `DesgloseCosto.java` y `FormateadorDesglose.java` (desglose completo y presentación separada).
3. `01_Proyecto/src/test/java/com/upsjb/soporte/ej01_calculo/CalculadoraCostoServicioTest.java`.

### Cómo demostrarlo en vivo
1. **Señala los 6 defectos del código legado `Gestion.proc`:**
   1. Nombres crípticos (`proc`, `t`, `c`, `u`, `x`).
   2. Duplicación entre `SOFTWARE` y `HARDWARE` (**STUPID — D: Duplication**).
   3. Uso de `double` para dinero.
   4. Reglas erróneas: aplicaba descuento sobre la urgencia, omitía el tramo 15% (6–10 equipos) y no tenía prioridad `CRITICA`.
   5. Falta total de validaciones (falla con `null` y acepta 0 o más de 10 equipos).
   6. Mezcla del cálculo con `System.out.println` antes del descuento corporativo (**STUPID — U: Untestability**).
2. **Explica el orden exacto del cálculo en `CalculadoraCostoServicio`:**
   - Ejemplo clave: **6 equipos HARDWARE, cliente corporativo, prioridad CRÍTICA**:
     - Tarifa base: `6 × 100 = S/ 600.00`
     - Descuento volumen (15%): `- S/ 90.00` → subtotal `S/ 510.00`
     - Descuento corporativo (5% sobre subtotal, sin urgencia): `- S/ 25.50` → `S/ 484.50`
     - Recargo CRÍTICA: `+ S/ 70.00` → **Total final: `S/ 554.50`** (`HALF_UP` solo al final).
3. **Ejecuta las pruebas unitarias del Punto 1 (13 pruebas):**
   ```powershell
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml test -Dtest=CalculadoraCostoServicioTest
   ```
   - Muestra en consola: **13/13 en verde** (límites 1, 2, 3, 5, 6, 10; rechazos 0, 11, tipo inválido y prioridad nula; y el caso corporativo crítico `S/ 554.50`).

---

## PUNTO 2 — Patrones de Diseño y Flujo de Atención (`ej02_patrones`)

### Qué archivos y diagramas mostrar
1. **Diagramas UML** en `03_Diagramas/`:
   - `diagrama_clases_ej02.png` (muestra Adapter + State + Observer + integración con `CalculadoraCostoServicio`).
   - `diagrama_secuencia_transicion_ej02.png` (flujo de `REGISTRADA -> ASIGNADA` emitiendo 1 único evento).
2. **Código en `01_Proyecto/src/main/java/com/upsjb/soporte/ej02_patrones/`:**
   - **Adapter:** `adapter/NotificadorLegacy.java` (**idéntica al enunciado, sin modificar**), `adapter/Notificador.java` (contrato propio) y `adapter/NotificadorLegacyAdapter.java`.
   - **State:** `state/EstadoSolicitudState.java` y las 6 clases concretas (`EstadoRegistrada`, `EstadoAsignada`, `EstadoEnAtencion`, `EstadoEnEspera`, `EstadoResuelta`, `EstadoCancelada`). Recalca que **no existe ningún `switch` centralizado**.
   - **Observer:** `observer/PublicadorEventosEstado.java` (usa `LinkedHashSet` para evitar duplicados), `observer/ObservadorNotificacionCliente.java` (usa el Adapter) y `observer/ObservadorAuditoria.java`.
   - **Contexto integrador:** `SolicitudContexto.java` (reutiliza `CalculadoraCostoServicio` del Punto 1 y solo publica 1 evento si el estado concreto acepta la transición).
3. **Pruebas:** `FlujoSolicitudPatronesTest.java`.

### Cómo demostrarlo en vivo
1. Muestra brevemente ambos diagramas PNG explicando cómo colaboran los 3 patrones.
2. Ejecuta las pruebas del Punto 2 (10 pruebas):
   ```powershell
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml test -Dtest=FlujoSolicitudPatronesTest
   ```
   - Señala que pasan los 8 escenarios obligatorios (flujo completo, espera/reanudación conservando técnico, cancelación con motivo, resolución sin diagnóstico, asignación sin técnico, salto inválido, repetición de estado y estados terminales) + sustitución del Adapter con Mockito, comprobando **0 eventos en rechazos**.

---

## PUNTO 3 — Sistema Web y Persistencia Transaccional (`ej03_web`)

### Qué mostrar en el navegador (`http://localhost:8080`)
1. **Dashboard dinámico (`/dashboard`):**
   - Muestra las tarjetas KPI (total de solicitudes, urgentes/críticas abiertas, ingresos solo de `RESUELTA`, resueltas vs canceladas) y los dos gráficos Chart.js (distribución en los 6 estados y carga activa por técnico).
   - Recalca que **no hay números fijos**: todo viene de PostgreSQL (`DashboardService`).
2. **Clientes (`/clientes`) y Técnicos (`/tecnicos`):**
   - Muestra los **12 clientes** (5 corporativos, 7 regulares) y los **6 técnicos** (5 activos + **Marcos Antonio Silva Vargas inactivo**).
   - **Prueba de regla 1 (eliminación restringida):** intenta eliminar un cliente o técnico que tenga solicitudes → el servidor rechaza con alerta roja.
   - **Prueba de regla 2 (documento único):** intenta crear un cliente con el documento `20512345601` → validación del servidor rechaza por duplicidad.
3. **Listado con filtros combinables y paginación (`/solicitudes`):**
   - Muestra que hay **60 solicitudes** paginadas de **10 en 10** en orden de fecha descendente.
   - Combina varios filtros (por ejemplo: Estado `RESUELTA`, Prioridad `CRITICA` y un rango de fechas) y pulsa **Aplicar filtros**.
4. **Ciclo de vida completo + recálculo del Dashboard (`/solicitudes/nueva`):**
   - Crea una solicitud: Cliente corporativo (`Agroexportadora Sol de Ica`), `HARDWARE`, `6 equipos`, `CRITICA`.
   - Comprueba que se guarda como `REGISTRADA`, versión `v0` y total **`S/ 554.50`** calculado por el servidor (reutilizando Punto 1).
   - En el detalle de la solicitud:
     - Asígnala a un técnico activo compatible (`Ana Lucía Torres Chávez` - Hardware) → pasa a `ASIGNADA` (`v1`) y aparece el registro en el **Historial de Cambios de Estado**.
     - Inicia atención (`EN_ATENCION`, `v2`) → Ponla en espera con motivo (`EN_ESPERA`, `v3`, **conserva al técnico**) → Reanúdala con observación (`EN_ATENCION`, `v4`) → Resuélvela con diagnóstico (`RESUELTA`, `v5`).
     - Comprueba que en `RESUELTA` desaparecen las opciones de editar/eliminar (estado terminal bloqueado).
   - Vuelve a `/dashboard` y muestra que **Total Solicitudes** e **Ingresos Resueltas** aumentaron automáticamente en `S/ 554.50`.

### Qué mostrar en código y pruebas automatizadas (PostgreSQL real)
1. En `SolicitudRepository.java`, señala los **Query Methods reales** (`existsByDocumento`, `existsByClienteId`, `existsByTecnicoId`, `countByEstado`, `countByPrioridadInAndEstadoNotIn`).
2. En `SolicitudService.java`, señala `@Transactional` en `cambiarEstado` (guarda `Solicitud` + `HistorialEstado` juntos y publica el Observer en `afterCommit()`), y en `Solicitud.java` señala `@Version`.
3. Ejecuta las pruebas de integración contra PostgreSQL real (7 pruebas):
   ```powershell
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml test -Dtest=SolicitudPersistenciaIntegrationTest
   ```
   - Esto demuestra en vivo: carga Flyway 12/6/60 + 175 historiales, duplicidad, técnico inactivo/incompatible, **rollback transaccional real con 0 eventos Observer** y **rechazo de versión obsoleta (`@Version`)**.

---

## PUNTO 4 — API RESTful, Idempotencia y Hosting (`ej04_api`)

### Qué demostrar en Postman (colección `04_Pruebas/soporte_tecnico_api.postman_collection.json`)
Ejecuta las peticiones en orden (o con **Collection Runner**) mostrando los códigos HTTP y el formato estándar de error `{ "codigo", "mensaje", "fecha" }`:
1. **`GET /api/clientes`** → `200 OK`.
2. **`POST /api/clientes`** → `201 Created`, y repetir el mismo documento → `409 Conflict` (`DOCUMENTO_DUPLICADO`).
3. **`POST /api/solicitudes`** con header `Idempotency-Key`:
   - **1ra vez:** `201 Created` (calcula `S/ 554.50`, `estado: REGISTRADA`, `version: 0`, guarda el `id`).
   - **2da vez (misma clave + mismo cuerpo):** `200 OK` devolviendo **exactamente el mismo `id`** sin crear duplicado.
   - **3ra vez (misma clave + diferente `cantidadEquipos`):** `409 Conflict` (`IDEMPOTENCY_KEY_CONFLICTO`).
4. **Validaciones y 404:**
   - `POST /api/solicitudes` con `cantidadEquipos: 11` → `400 Bad Request`.
   - `GET /api/solicitudes/999999` → `404 Not Found`.
5. **Transiciones, versión obsoleta e historial:**
   - `GET /api/solicitudes/{id}` → `200 OK` (muestra `estado` y `version: 0`).
   - `PATCH /api/solicitudes/{id}/estado` (`ASIGNADA`, `version: 0`, `tecnicoId: 2`) → `200 OK` (`version: 1`).
   - `PATCH /api/solicitudes/{id}/estado` repitiendo `version: 0` → `409 Conflict` (`CONFLICTO_VERSION`).
   - `PATCH /api/solicitudes/{id}/estado` con `version: 1` pero salto inválido `RESUELTA` → `409 Conflict` (`TRANSICION_NO_PERMITIDA`).
   - `GET /api/solicitudes/{id}/historial` → `200 OK` con historial cronológico.
6. **Filtros y Dashboard API:**
   - `GET /api/solicitudes?estado=ASIGNADA&prioridad=CRITICA&page=0&size=10` → `200 OK`.
   - `GET /api/dashboard` → `200 OK` con las mismas cifras de la web.
7. **Integración real API → Web MVC:**
   - Abre en el navegador `http://localhost:8080/solicitudes/{id}` (con el ID recién creado desde Postman) y comprueba que aparece exactamente el mismo registro, costo e historial.

### Pruebas de concurrencia y Hosting
1. Ejecuta las pruebas de integración de la API (incluye **5 hilos simultáneos** con la misma `Idempotency-Key` garantizando 1 solo registro en PostgreSQL):
   ```powershell
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml test -Dtest=ApiRestIntegrationTest
   ```
2. Para ejecutar **todas las pruebas juntas (35/35 en verde)**:
   ```powershell
   & "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3\plugins\maven\lib\maven3\bin\mvn.cmd" -f d:\ExamenFinal\01_Proyecto\pom.xml test
   ```
3. Muestra la carpeta `05_Hosting/` (`Dockerfile`, `render.yaml`, `docker-compose.yml`, `.env.example` sin contraseñas) y `04_Pruebas/evidencia_ejecucion_api_live.txt` (que demuestra persistencia tras reiniciar completamente el servidor).
   - *Nota:* Si vas a presentar el despliegue en nube pública HTTPS, sigue los 4 pasos de `05_Hosting/INSTRUCCIONES_DESPLIEGUE.md` con tu cuenta de GitHub + Render y actualiza `baseUrl` en Postman con tu URL HTTPS real.

---

## Preguntas frecuentes del docente y respuestas directas

| Pregunta probable | Respuesta corta y precisa |
| --- | --- |
| **¿Por qué `BigDecimal` y no `double`?** | `double` tiene errores de precisión binaria en montos financieros; `BigDecimal` opera en base 10 y permite redondear con `HALF_UP` únicamente en el total final. |
| **¿Dónde se evita el `switch` centralizado en State?** | Cada uno de los 6 estados es una clase concreta que implementa `EstadoSolicitudState` y solo acepta sus propios destinos y precondiciones; los terminales heredan el rechazo total. |
| **¿Cómo evitas notificaciones falsas si hay rollback?** | `SolicitudService.cambiarEstado` registra la publicación del `PublicadorEventosEstado` dentro de `TransactionSynchronization.afterCommit()`, así que un rollback jamás notifica ni audita. |
| **¿Cómo controlas concurrencia al editar o cambiar estado?** | Combinando `@Version` en JPA (`Solicitud`) con la verificación explícita de la versión enviada; el segundo cambio con versión obsoleta recibe HTTP `409 CONFLICTO_VERSION`. |
| **¿Qué pasa si llegan 2 `POST /api/solicitudes` al mismo tiempo con la misma `Idempotency-Key`?** | `IdempotenciaTransaccionHelper` ejecuta cada intento en `REQUIRES_NEW` sobre el índice `UNIQUE(clave)` de PostgreSQL; solo uno confirma (`201`) y el otro revierte, lee el ganador confirmado y devuelve `200` con el mismo ID (o `409` si el hash SHA-256 difiere). |
| **¿Cómo incluyes todo el día final en el filtro de fechas?** | En `SolicitudSpecifications`, `fechaDesde` usa `>= fechaDesde.atStartOfDay()` y `fechaHasta` usa `< fechaHasta.plusDays(1).atStartOfDay()`. |
