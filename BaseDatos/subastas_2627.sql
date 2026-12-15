-- Sistema Distribuido de Subastas
-- Creación de la base de datos

CREATE DATABASE IF NOT EXISTS subastas_2627
CHARACTER SET utf8mb4;

USE subastas_2627;

-- Registro de compradores y proveedores

CREATE TABLE participantes (
    id_participante INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    tipo ENUM('comprador', 'proveedor') NOT NULL,
    estado ENUM('activo', 'suspendido') DEFAULT 'activo' NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Registro de los lotes publicados por los proveedores

CREATE TABLE lotes_subasta (
    id_lote INT AUTO_INCREMENT PRIMARY KEY,
    id_proveedor INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    precio_inicial DECIMAL(12,2) NOT NULL,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NOT NULL,
    estado ENUM('programado', 'abierto', 'cerrado')
        NOT NULL DEFAULT 'programado',

    FOREIGN KEY (id_proveedor)
        REFERENCES participantes(id_participante),

    CHECK (precio_inicial > 0),
    CHECK (fecha_fin > fecha_inicio)
);

-- Registro de las ofertas realizadas por los participantes

CREATE TABLE pujas (
    id_puja INT AUTO_INCREMENT PRIMARY KEY,
    id_lote INT NOT NULL,
    id_participante INT NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    fecha_puja TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (id_lote)
        REFERENCES lotes_subasta(id_lote),

    FOREIGN KEY (id_participante)
        REFERENCES participantes(id_participante),

    CHECK (monto > 0)
);

-- Permite relacionar la puja ganadora con su lote

ALTER TABLE pujas
ADD UNIQUE (id_lote, id_puja);

-- Registro del resultado definitivo de cada subasta

CREATE TABLE transacciones_cierre (
    id_transaccion INT AUTO_INCREMENT PRIMARY KEY,
    id_lote INT NOT NULL UNIQUE,
    id_puja_ganadora INT,
    fecha_cierre TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resultado ENUM('adjudicado', 'sin_ofertas') NOT NULL,

    FOREIGN KEY (id_lote)
        REFERENCES lotes_subasta(id_lote),

    FOREIGN KEY (id_lote, id_puja_ganadora)
        REFERENCES pujas(id_lote, id_puja),

    -- Una subasta adjudicada debe tener una puja ganadora

    CHECK (
        (resultado = 'adjudicado'
            AND id_puja_ganadora IS NOT NULL)
        OR
        (resultado = 'sin_ofertas'
            AND id_puja_ganadora IS NULL)
    )
);