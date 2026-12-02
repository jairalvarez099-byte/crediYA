-- HU-01 | PASO 12 | CAPA: BASE DE DATOS
-- Tabla que se crea al arrancar la aplicación si no existe.
-- HU-01: tabla de usuarios (solicitantes) del microservicio AUTENTICACION
CREATE TABLE IF NOT EXISTS usuarios (
    -- BIGSERIAL: PostgreSQL genera el id automáticamente
    id                 BIGSERIAL PRIMARY KEY,
    nombres            VARCHAR(100)   NOT NULL,
    apellidos          VARCHAR(100)   NOT NULL,
    fecha_nacimiento   DATE,
    direccion          VARCHAR(200),
    telefono           VARCHAR(20),
    correo_electronico VARCHAR(150)   NOT NULL,
    salario_base       NUMERIC(12, 2) NOT NULL,
    -- Segunda defensa: correo único también en la BD
    CONSTRAINT uk_usuarios_correo UNIQUE (correo_electronico),
    -- Segunda defensa: rango del salario también en la BD
    CONSTRAINT ck_usuarios_salario CHECK (salario_base >= 0 AND salario_base <= 15000000)
);
