# Base de Datos PostgreSQL — Inicialización y Migraciones

Este directorio contiene los scripts SQL oficiales (gestionados por **Flyway** en `01_Proyecto/src/main/resources/db/migration/`) para crear el esquema y cargar los datos ficticios reproducibles del sistema.

## Archivos incluidos

1. `V1__esquema_inicial.sql`: crea las tablas `clientes`, `tecnicos`, `solicitudes`, `historial_estado` y `registro_idempotencia`, la secuencia `seq_codigo_solicitud`, claves foráneas, restricciones `UNIQUE`, restricciones `CHECK` e índices de consulta.
2. `V2__datos_iniciales.sql`: carga los datos reproducibles exigidos por el examen:
   - **12 clientes** (5 corporativos y 7 regulares).
   - **6 técnicos** (5 activos y 1 inactivo; especialidades `SOFTWARE`, `HARDWARE` y `AMBAS`).
   - **60 solicitudes** distribuidas equitativamente en los **6 estados** (10 por estado), con costos exactos calculados bajo las reglas del Ejercicio 01.
   - **175 registros en `historial_estado`** coherentes con la matriz de transiciones permitidas del Ejercicio 02.

## Opciones de Inicialización

### Opción A — Docker Compose (PostgreSQL 16 + App)
```bash
docker compose -f 05_Hosting/docker-compose.yml up --build
```
Flyway ejecutará automáticamente `V1__esquema_inicial.sql` y `V2__datos_iniciales.sql` al iniciar Spring Boot.

### Opción B — PostgreSQL instalado localmente
1. Cree la base de datos:
   ```sql
   CREATE DATABASE soporte_tecnico;
   ```
2. Configure las variables de entorno `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` (ver `05_Hosting/.env.example`).
3. Ejecute la aplicación Spring Boot; Flyway migrará automáticamente el esquema y los datos iniciales.

### Opción C — Perfil `local` (PostgreSQL real embebido sin Docker)
Si el equipo no cuenta con Docker ni servidor PostgreSQL externo:
```bash
mvn -f 01_Proyecto/pom.xml spring-boot:run -Dspring-boot.run.profiles=local
```
Spring Boot iniciará automáticamente un servidor PostgreSQL real (vía Zonky Embedded PostgreSQL) persistiendo sus archivos en `.pgdata-local` y ejecutando Flyway `V1` y `V2`.
