# Despliegue en Hosting Cloud — Railway (Java 21 + HTTPS + PostgreSQL Nativo Persistente)

> **Plataforma seleccionada:** **Railway** (`https://railway.com`) — sin Render, sin Neon y sin Supabase.
> Aloja el contenedor **Spring Boot (Java 21)** y el servidor **PostgreSQL 16 nativo con volumen persistente** dentro del mismo proyecto con dominio **HTTPS automático**.

## Repositorio GitHub

- **Repositorio:** `https://github.com/JQPK/ExamenFinalADS`

## Arquitectura de Despliegue Segura

- **Contenedor:** `01_Proyecto/Dockerfile` (multi-stage Maven 3.9 + Eclipse Temurin 21 JRE, usuario no-root `appuser`).
- **Base de datos:** PostgreSQL 16 nativo de Railway (volumen persistente entre reinicios) + migraciones automáticas Flyway (`V1` esquema + `V2` datos iniciales).
- **Secretos:** Todas las credenciales se inyectan exclusivamente por variables de entorno en Railway. No existe ninguna contraseña real en el código ni en Git.

---

## Pasos de Despliegue en Railway (5 minutos)

1. Ingresar a [https://railway.com](https://railway.com) e iniciar sesión con tu cuenta de GitHub.
2. Clic en **New Project** → **Deploy from GitHub repo** → seleccionar **`JQPK/ExamenFinalADS`**.
3. En la configuración del servicio web (`Settings`):
   - **Root Directory:** `01_Proyecto`
   - Railway detectará automáticamente `01_Proyecto/Dockerfile` y `01_Proyecto/railway.toml`.
4. Dentro del mismo proyecto de Railway, clic en **+ Create** → **Database** → **Add PostgreSQL** (PostgreSQL nativo con volumen persistente).
5. En el servicio web Spring Boot → pestaña **Variables**, vincular las referencias del servicio PostgreSQL:
   - `PGHOST` = `${{Postgres.PGHOST}}`
   - `PGPORT` = `${{Postgres.PGPORT}}`
   - `PGDATABASE` = `${{Postgres.PGDATABASE}}`
   - `PGUSER` = `${{Postgres.PGUSER}}`
   - `PGPASSWORD` = `${{Postgres.PGPASSWORD}}`
   - `THYMELEAF_CACHE` = `true`
6. En el servicio web → pestaña **Settings** → **Networking** → **Generate Domain** (genera la URL pública HTTPS `https://<tu-app>.up.railway.app`, puerto `8080`).
7. Esperar a que termine el despliegue y verificar:
   - Web Thymeleaf: `https://<tu-app>.up.railway.app/dashboard`
   - API REST: `https://<tu-app>.up.railway.app/api/dashboard`
8. Actualizar `04_Pruebas/produccion.postman_environment.json` con la URL HTTPS real y ejecutar la colección Postman en producción + prueba de reinicio del servicio.
