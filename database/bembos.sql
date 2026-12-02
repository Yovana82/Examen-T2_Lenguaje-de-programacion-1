CREATE DATABASE IF NOT EXISTS dbBembos
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE dbBembos;

CREATE TABLE IF NOT EXISTS sucursal (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    region VARCHAR(80) NOT NULL,
    provincia VARCHAR(80) NOT NULL,
    distrito VARCHAR(80) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    fecha_registro DATE NOT NULL,
    gerente VARCHAR(120) NOT NULL,
    dni_gerente CHAR(8) NOT NULL,
    abierta BOOLEAN NOT NULL,
    CONSTRAINT chk_sucursal_dni CHECK (dni_gerente REGEXP '^[0-9]{8}$'),
    CONSTRAINT chk_sucursal_estado CHECK (abierta IN (0, 1))
);
