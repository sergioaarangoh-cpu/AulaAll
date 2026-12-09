CREATE DATABASE IF NOT EXISTS aulaall
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE aulaall;

DROP TABLE IF EXISTS lectura;
DROP TABLE IF EXISTS favorito;
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS area;
DROP TABLE IF EXISTS usuario;
DROP TABLE IF EXISTS rol;

CREATE TABLE rol (
    id_rol INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(20) NOT NULL,
    CONSTRAINT pk_rol PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre),
    CONSTRAINT ck_rol_nombre CHECK (nombre IN ('estudiante', 'docente'))
) ENGINE = InnoDB;

CREATE TABLE usuario (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    contrasenia_hash VARCHAR(255) NOT NULL,
    id_rol INT NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tamanio_letra INT NOT NULL DEFAULT 18,
    tema_color VARCHAR(20) NOT NULL DEFAULT 'azul',
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol) ON DELETE RESTRICT,
    CONSTRAINT ck_usuario_tamanio CHECK (tamanio_letra BETWEEN 14 AND 32),
    CONSTRAINT ck_usuario_tema CHECK (tema_color IN ('azul', 'claro', 'oscuro', 'sepia'))
) ENGINE = InnoDB;

CREATE TABLE area (
    id_area INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    CONSTRAINT pk_area PRIMARY KEY (id_area),
    CONSTRAINT uq_area_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE material (
    id_material INT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    contenido TEXT NOT NULL,
    tiempo_lectura_min INT NOT NULL,
    fecha_publicacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_area INT NOT NULL,
    id_docente INT NOT NULL,
    CONSTRAINT pk_material PRIMARY KEY (id_material),
    CONSTRAINT fk_material_area FOREIGN KEY (id_area) REFERENCES area (id_area) ON DELETE RESTRICT,
    CONSTRAINT fk_material_docente FOREIGN KEY (id_docente) REFERENCES usuario (id_usuario) ON DELETE RESTRICT,
    CONSTRAINT ck_material_tiempo CHECK (tiempo_lectura_min > 0)
) ENGINE = InnoDB;

CREATE INDEX ix_material_titulo ON material (titulo);

CREATE TABLE favorito (
    id_usuario INT NOT NULL,
    id_material INT NOT NULL,
    fecha_guardado DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_favorito PRIMARY KEY (id_usuario, id_material),
    CONSTRAINT fk_favorito_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_favorito_material FOREIGN KEY (id_material) REFERENCES material (id_material) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE lectura (
    id_usuario INT NOT NULL,
    id_material INT NOT NULL,
    posicion INT NOT NULL DEFAULT 0,
    fecha_ultima_lectura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lectura PRIMARY KEY (id_usuario, id_material),
    CONSTRAINT fk_lectura_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE CASCADE,
    CONSTRAINT fk_lectura_material FOREIGN KEY (id_material) REFERENCES material (id_material) ON DELETE CASCADE,
    CONSTRAINT ck_lectura_posicion CHECK (posicion >= 0)
) ENGINE = InnoDB;

CREATE INDEX ix_lectura_historial ON lectura (id_usuario, fecha_ultima_lectura);
