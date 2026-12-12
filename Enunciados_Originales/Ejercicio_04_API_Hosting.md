# Ejercicio 4. API RESTFUL Y DESPLIEGUE EN HOSTING

**Puntaje: 5 puntos.**

Exponga los servicios de la pregunta 03 a través de una API RESTful y publique la aplicación web completa en Internet. La API y MVC deben compartir la misma lógica y base de datos.

## Endpoints mínimos

| Método y recurso | Operación |
| --- | --- |
| GET /api/clientes | Listado de clientes. |
| POST /api/clientes | Registro con validación de documento único. |
| GET /api/solicitudes | Filtros y paginación (page, size). |
| GET /api/solicitudes/{id} | Detalle con estado y versión. |
| POST /api/solicitudes | Registro y cálculo automático; clave de idempotencia. |
| PATCH /api/solicitudes/{id}/estado | Transición con estado destino, versión y datos requeridos. |
| GET /api/solicitudes/{id}/historial | Historial cronológico. |
| GET /api/dashboard | Indicadores dinámicos compartidos con MVC. |

## Condiciones de implementación

1. Use DTO de entrada/salida y validación de datos. Devuelva 200 (consulta/cambio), 201 (creación), 400 (entrada inválida), 404 (recurso inexistente) y 409 (duplicidad, transición no permitida o versión obsoleta). Estandarice los errores con código, mensaje y fecha.
2. En POST de solicitudes exija el encabezado Idempotency-Key. La primera petición válida crea una solicitud; repetir clave y contenido devuelve 200 con el mismo ID, sin crear duplicados; reutilizar la clave con contenido diferente devuelve 409. Persista la clave y garantice unicidad incluso con peticiones simultáneas.
3. Despliegue Spring Boot y la interfaz Thymeleaf en un hosting compatible con Java, con HTTPS y base de datos persistente. Configure las credenciales mediante variables de entorno. Comparta URL pública y repositorio accesible al docente. No se acepta localhost ni una página estática como hosting.
4. Ejecute y exporte una colección Postman contra la URL pública: creación válida, repetición de clave, clave con otro contenido, cantidad inválida, ID inexistente, transición válida e inválida, versión obsoleta y filtros. Compruebe que el registro creado por API aparece en la web y permanece tras reiniciar la aplicación.

## Rúbrica de evaluación

| Criterio verificable | Pts. |
| --- | --- |
| Endpoints, DTO, validaciones y respuestas HTTP | 1.25 |
| Idempotencia, concurrencia e integración MVC/API | 1.00 |
| Hosting funcional HTTPS y persistencia real | 1.50 |
| Pruebas Postman en producción y evidencias | 0.75 |
| Configuración segura y documentación reproducible | 0.50 |
| TOTAL | 5.00 |
