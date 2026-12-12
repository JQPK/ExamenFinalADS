# Examen Final — Arquitectura de Software

**Universidad Privada San Juan Bautista**  
Escuela Profesional de Ingeniería de Sistemas

| Datos | Información |
| --- | --- |
| Apellidos y nombres | |
| Código de estudiante | |
| Modalidad | Presencial, práctica |
| Asignatura | Arquitectura de Software |
| Semestre | 2026-II |
| Docente | Ing. Luis Alfredo Castillón Siguas |
| Ciclo | VIII |
| Sede | Ica |
| Fecha | …/…/2026 |
| Nota | |

---

## Arquitectura Integrada (Un Solo Sistema para los 4 Ejercicios)

Los cuatro ejercicios del examen están integrados en **un único proyecto Spring Boot** ubicado en `01_Proyecto/`, organizado en cuatro paquetes que se reutilizan acumulativamente:

```text
01_Proyecto/src/main/java/com/upsjb/soporte/
├── SoporteTecnicoApplication.java   # Arranque único (Web MVC + API REST + PostgreSQL)
├── ej01_calculo/                    # Ejercicio 1: BigDecimal, enums, validaciones y desglose
├── ej02_patrones/                   # Ejercicio 2: Adapter (NotificadorLegacy intacto), State (6 clases), Observer
├── ej03_web/                        # Ejercicio 3: MVC Thymeleaf, Bootstrap 5, Chart.js, JPA, Flyway, @Version
└── ej04_api/                        # Ejercicio 4: API REST (8 endpoints), errores 400/404/409 e Idempotency-Key
```

---

## Estructura de Carpetas del Entregable

| Carpeta / Archivo | Contenido |
| --- | --- |
| `01_Proyecto/` | Proyecto Spring Boot 3.3.4 / Java 21 completo (`pom.xml`, código fuente de los 4 ejercicios, vistas Thymeleaf, Flyway, `Dockerfile` y pruebas). |
| `02_BaseDatos/` | Scripts SQL oficiales (`V1__esquema_inicial.sql`, `V2__datos_iniciales.sql`) e instrucciones de inicialización. |
| `03_Diagramas/` | Diagramas UML PlantUML (`.puml` y `.png`): clases Ej. 02, secuencia Ej. 02 y modelo ER Ej. 03. |
| `04_Pruebas/` | Reportes JUnit Surefire (`surefire-reports/`), colección Postman JSON y entornos, evidencia de ejecución en vivo (`evidencia_ejecucion_api_live.txt`) y capturas reales de la web (`capturas/`). |
| `05_Hosting/` | `Dockerfile`, `railway.toml`, `docker-compose.yml`, `.env.example` (sin secretos) e instrucciones de despliegue HTTPS en Railway. |
| `06_Informe.pdf` | Informe técnico completo (diagnóstico, patrones, arquitectura, resultados reales y limitaciones). |
| `07_UsoIA.pdf` | Bitácora real de uso de inteligencia artificial y verificaciones realizadas. |
| `Enunciados_Originales/` | Los 4 enunciados originales del examen (`Ejercicio_01` a `Ejercicio_04`) conservados sin modificación. |
| `GUIA_EXPOSICION.md` | **Guía única paso a paso** para demostrar y sustentar en vivo los 4 puntos del examen. |
| `README.md` | Documentación general, requisitos y comandos de ejecución. |

---

## Requisitos y Ejecución Local

- **Java 21** y **Maven 3.9+**.
- **PostgreSQL 16** (opcional en local: el perfil `local` levanta un servidor PostgreSQL real embebido persistente sin requerir Docker).

### 1. Ejecutar la aplicación localmente (Web + API + PostgreSQL real)
```bash
mvn -f 01_Proyecto/pom.xml spring-boot:run -Dspring-boot.run.profiles=local
```
- Interfaz Web: `http://localhost:8080/dashboard`
- API REST: `http://localhost:8080/api/dashboard`

### 2. Ejecutar con Docker Compose (PostgreSQL 16 + Spring Boot)
```bash
docker compose -f 05_Hosting/docker-compose.yml up --build
```

### 3. Ejecutar la suite completa de pruebas (35 pruebas JUnit 5)
```bash
mvn -f 01_Proyecto/pom.xml test
```
> **Resultados reales verificados:** 35/35 pruebas JUnit 5 aprobadas (13 Ej. 01 + 10 Ej. 02 + 7 integración PostgreSQL Ej. 03 + 5 API y concurrencia Ej. 04) + 17/17 pruebas en vivo sobre el JAR empaquetado incluyendo reinicio completo del servidor.

---

## Estado de Hosting Público (Ejercicio 04)

- **Repositorio GitHub:** `https://github.com/JQPK/ExamenFinalADS`
- **Plataforma:** Railway (Java 21 Docker + PostgreSQL nativo persistente + HTTPS automático; ver `05_Hosting/INSTRUCCIONES_DESPLIEGUE.md`).
- **URL pública HTTPS:** Pendiente de confirmación tras finalizar despliegue en Railway. No se incluyen URLs ficticias ni contraseñas en el repositorio.
