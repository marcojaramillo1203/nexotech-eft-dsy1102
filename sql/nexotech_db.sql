CREATE DATABASE IF NOT EXISTS nexotech_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nexotech_db;

DROP TABLE IF EXISTS pcs_escritorio;
DROP TABLE IF EXISTS celulares;
DROP TABLE IF EXISTS notebooks;
DROP TABLE IF EXISTS equipos;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE equipos (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo ENUM('NOTEBOOK', 'CELULAR', 'PC_ESCRITORIO') NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    precio_base DECIMAL(12, 2) NOT NULL,
    estado ENUM('RESERVADO', 'PREPARANDO', 'LISTO_ENTREGA', 'ENTREGADO') NOT NULL DEFAULT 'RESERVADO',
    id_cliente INT NOT NULL,
    CONSTRAINT fk_equipos_clientes
        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

CREATE TABLE notebooks (
    codigo VARCHAR(10) PRIMARY KEY,
    ram_gb INT NOT NULL,
    tipo_almacenamiento VARCHAR(20) NOT NULL,
    CONSTRAINT fk_notebooks_equipos
        FOREIGN KEY (codigo) REFERENCES equipos(codigo)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE celulares (
    codigo VARCHAR(10) PRIMARY KEY,
    almacenamiento_gb INT NOT NULL,
    red_movil VARCHAR(10) NOT NULL,
    CONSTRAINT fk_celulares_equipos
        FOREIGN KEY (codigo) REFERENCES equipos(codigo)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE pcs_escritorio (
    codigo VARCHAR(10) PRIMARY KEY,
    potencia_fuente_w INT NOT NULL,
    formato_gabinete VARCHAR(20) NOT NULL,
    CONSTRAINT fk_pcs_equipos
        FOREIGN KEY (codigo) REFERENCES equipos(codigo)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

INSERT INTO clientes (rut, nombre_completo, telefono, correo) VALUES
('18456123-K', 'Camila Rojas Morales', '987654321', 'camila.rojas@correo.cl'),
('19234876-5', 'Matias Fuentes Diaz', '976543210', 'matias.fuentes@correo.cl'),
('17890432-1', 'Valentina Soto Vega', '965432109', 'valentina.soto@correo.cl'),
('20112345-8', 'Diego Paredes Munoz', '954321098', 'diego.paredes@correo.cl');

INSERT INTO equipos (codigo, tipo, marca, modelo, precio_base, estado, id_cliente) VALUES
('NX-1001', 'NOTEBOOK', 'Lenovo', 'ThinkPad T14 Gen 4', 790000, 'PREPARANDO', 1),
('NX-1002', 'CELULAR', 'Samsung', 'Galaxy S24', 680000, 'LISTO_ENTREGA', 2),
('NX-1003', 'PC_ESCRITORIO', 'ASUS', 'ROG Strix Custom', 1150000, 'RESERVADO', 3),
('NX-1004', 'NOTEBOOK', 'HP', 'Pavilion 15', 520000, 'ENTREGADO', 1),
('NX-1005', 'CELULAR', 'Xiaomi', 'Redmi Note 13', 240000, 'RESERVADO', 4);

INSERT INTO notebooks (codigo, ram_gb, tipo_almacenamiento) VALUES
('NX-1001', 16, 'NVMe'),
('NX-1004', 8, 'SSD');

INSERT INTO celulares (codigo, almacenamiento_gb, red_movil) VALUES
('NX-1002', 256, '5G'),
('NX-1005', 128, '4G');

INSERT INTO pcs_escritorio (codigo, potencia_fuente_w, formato_gabinete) VALUES
('NX-1003', 850, 'ATX');
