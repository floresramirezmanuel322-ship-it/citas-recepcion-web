CREATE DATABASE IF NOT EXISTS citas_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE citas_db;

CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(60) NOT NULL,
    apellidos VARCHAR(60) NOT NULL,
    dni VARCHAR(8) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(15),
    correo VARCHAR(100),
    PRIMARY KEY (id),
    UNIQUE KEY uk_clientes_dni (dni)
) ENGINE=InnoDB;
