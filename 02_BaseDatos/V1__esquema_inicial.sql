-- =============================================================================
-- V1: Esquema inicial PostgreSQL — Sistema Integrador de Soporte Técnico
-- =============================================================================

CREATE TABLE clientes (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    documento       VARCHAR(20)  NOT NULL,
    correo          VARCHAR(120) NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_clientes_documento UNIQUE (documento),
    CONSTRAINT ck_clientes_tipo CHECK (tipo IN ('REGULAR', 'CORPORATIVO'))
);

CREATE TABLE tecnicos (
    id              BIGSERIAL PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    especialidad    VARCHAR(20)  NOT NULL,
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_tecnicos_especialidad CHECK (especialidad IN ('SOFTWARE', 'HARDWARE', 'AMBAS'))
);

CREATE TABLE solicitudes (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(30)    NOT NULL,
    cliente_id              BIGINT         NOT NULL,
    tecnico_id              BIGINT         NULL,
    tipo_servicio           VARCHAR(20)    NOT NULL,
    cantidad_equipos        INTEGER        NOT NULL,
    prioridad               VARCHAR(20)    NOT NULL,
    tarifa_base             NUMERIC(10, 2) NOT NULL,
    descuento_volumen       NUMERIC(10, 2) NOT NULL,
    descuento_corporativo   NUMERIC(10, 2) NOT NULL,
    recargo_urgencia        NUMERIC(10, 2) NOT NULL,
    costo_total             NUMERIC(10, 2) NOT NULL,
    estado                  VARCHAR(20)    NOT NULL,
    descripcion             VARCHAR(500)   NULL,
    diagnostico             VARCHAR(500)   NULL,
    fecha_registro          TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version                 BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT uk_solicitudes_codigo UNIQUE (codigo),
    CONSTRAINT fk_solicitudes_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_solicitudes_tecnico FOREIGN KEY (tecnico_id) REFERENCES tecnicos (id),
    CONSTRAINT ck_solicitudes_tipo CHECK (tipo_servicio IN ('SOFTWARE', 'HARDWARE')),
    CONSTRAINT ck_solicitudes_equipos CHECK (cantidad_equipos BETWEEN 1 AND 10),
    CONSTRAINT ck_solicitudes_prioridad CHECK (prioridad IN ('NORMAL', 'URGENTE', 'CRITICA')),
    CONSTRAINT ck_solicitudes_estado CHECK (estado IN (
        'REGISTRADA', 'ASIGNADA', 'EN_ATENCION', 'EN_ESPERA', 'RESUELTA', 'CANCELADA'
    ))
);

CREATE TABLE historial_estado (
    id              BIGSERIAL PRIMARY KEY,
    solicitud_id    BIGINT       NOT NULL,
    estado_anterior VARCHAR(20)  NULL,
    estado_nuevo    VARCHAR(20)  NOT NULL,
    detalle         VARCHAR(500) NOT NULL,
    fecha_cambio    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_solicitud FOREIGN KEY (solicitud_id)
        REFERENCES solicitudes (id) ON DELETE CASCADE,
    CONSTRAINT ck_historial_estado_anterior CHECK (
        estado_anterior IS NULL OR estado_anterior IN (
            'REGISTRADA', 'ASIGNADA', 'EN_ATENCION', 'EN_ESPERA', 'RESUELTA', 'CANCELADA'
        )
    ),
    CONSTRAINT ck_historial_estado_nuevo CHECK (estado_nuevo IN (
        'REGISTRADA', 'ASIGNADA', 'EN_ATENCION', 'EN_ESPERA', 'RESUELTA', 'CANCELADA'
    ))
);

CREATE TABLE registro_idempotencia (
    id              BIGSERIAL PRIMARY KEY,
    clave           VARCHAR(120) NOT NULL,
    payload_hash    VARCHAR(64)  NOT NULL,
    solicitud_id    BIGINT       NOT NULL,
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_idempotencia_clave UNIQUE (clave),
    CONSTRAINT fk_idempotencia_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitudes (id)
);

CREATE SEQUENCE seq_codigo_solicitud START WITH 1 INCREMENT BY 1;

-- Índices para filtros combinables, paginación y dashboard dinámico
CREATE INDEX idx_solicitudes_estado ON solicitudes (estado);
CREATE INDEX idx_solicitudes_prioridad ON solicitudes (prioridad);
CREATE INDEX idx_solicitudes_cliente ON solicitudes (cliente_id);
CREATE INDEX idx_solicitudes_tecnico ON solicitudes (tecnico_id);
CREATE INDEX idx_solicitudes_fecha_desc ON solicitudes (fecha_registro DESC);
CREATE INDEX idx_historial_solicitud_fecha ON historial_estado (solicitud_id, fecha_cambio ASC, id ASC);
