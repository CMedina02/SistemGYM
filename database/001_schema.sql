-- Run against the dedicated sistem_gym database as its owner.
-- Initial schema: run once on an empty database.
BEGIN;

CREATE TABLE miembros (
    id_miembro INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL CHECK (btrim(nombre) <> ''),
    apellidos VARCHAR(120) NOT NULL CHECK (btrim(apellidos) <> ''),
    correo VARCHAR(150),
    telefono VARCHAR(20),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE planes (
    id_plan INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE CHECK (btrim(nombre) <> ''),
    duracion_meses INTEGER NOT NULL CHECK (duracion_meses > 0),
    precio NUMERIC(10, 2) NOT NULL CHECK (precio > 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE membresias (
    id_membresia INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_miembro INTEGER NOT NULL REFERENCES miembros(id_miembro),
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE detalles_membresia (
    id_detalle INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_membresia INTEGER NOT NULL UNIQUE REFERENCES membresias(id_membresia),
    id_plan INTEGER NOT NULL REFERENCES planes(id_plan),
    fecha_inicio DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    precio_aplicado NUMERIC(10, 2) NOT NULL CHECK (precio_aplicado > 0),
    CHECK (fecha_vencimiento > fecha_inicio)
);

CREATE TABLE usuarios (
    id_usuario INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE CHECK (btrim(username) <> ''),
    password_hash VARCHAR(100) NOT NULL,
    rol VARCHAR(5) NOT NULL CHECK (rol IN ('ADMIN', 'USER')),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

COMMIT;
