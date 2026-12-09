DROP DATABASE IF EXISTS sellocraft_db;
DROP USER IF EXISTS 'alumno_javaexamen'@'localhost';

CREATE DATABASE IF NOT EXISTS sellocraft_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'alumno_javaexamen'@'localhost'
    IDENTIFIED BY 'duoc2026.';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON sellocraft_db.*
    TO 'alumno_javaexamen'@'localhost';

SHOW GRANTS FOR 'alumno_javaexamen'@'localhost';

USE sellocraft_db;

CREATE TABLE IF NOT EXISTS comprador (
    id_comprador INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orden_sello (
    id_orden INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    cantidad_unidades INT NOT NULL,
    estado ENUM('Pendiente', 'En proceso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
    tipo_sello ENUM('MANUAL', 'AUTOMATICO') NOT NULL,
    id_comprador INT NOT NULL,
    CONSTRAINT fk_orden_comprador
        FOREIGN KEY (id_comprador) REFERENCES comprador(id_comprador)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sello_manual (
    id_orden INT PRIMARY KEY,
    caracteres INT NOT NULL,
    material ENUM('goma', 'polímero') NOT NULL,
    CONSTRAINT fk_manual_orden
        FOREIGN KEY (id_orden) REFERENCES orden_sello(id_orden)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sello_automatico (
    id_orden INT PRIMARY KEY,
    tamano ENUM('pequeño', 'grande') NOT NULL,
    tinta ENUM('negra', 'color') NOT NULL,
    CONSTRAINT fk_automatico_orden
        FOREIGN KEY (id_orden) REFERENCES orden_sello(id_orden)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO comprador (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Clínica Dental Norte', 'contacto@clinicalnorte.cl'),
    ('ENT-0002', 'Estudio Jurídico Valdivia', 'admin@estudiovaldivia.cl');

SHOW TABLES;

USE sellocraft_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE sello_manual;
TRUNCATE TABLE sello_automatico;
TRUNCATE TABLE orden_sello;
TRUNCATE TABLE comprador;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO comprador (codigo, nombre, correo) VALUES
    ('ENT-0001', 'Clínica Dental Norte', 'contacto@clinicalnorte.cl'),
    ('ENT-0002', 'Estudio Jurídico Valdivia', 'admin@estudiovaldivia.cl'),
    ('ENT-0003', 'Colegio San Andrés', 'secretaria@sanandres.cl'),
    ('ENT-0004', 'Notaría Central', 'tramites@notariacentral.cl');

INSERT INTO orden_sello (codigo, descripcion, cantidad_unidades, estado, tipo_sello, id_comprador) VALUES
    ('SEL-0001', 'Timbre institucional dirección', 3, 'Pendiente', 'MANUAL', 1),
    ('SEL-0002', 'Sello fechador recepción', 5, 'En proceso', 'AUTOMATICO', 2),
    ('SEL-0003', 'Timbre firma abogado titular', 2, 'Finalizada', 'MANUAL', 2),
    ('SEL-0004', 'Sello pagado tesorería', 4, 'Pendiente', 'AUTOMATICO', 3),
    ('SEL-0005', 'Timbre despacho conforme', 6, 'En proceso', 'MANUAL', 4),
    ('SEL-0006', 'Sello certificado copia fiel', 1, 'Finalizada', 'AUTOMATICO', 4);

INSERT INTO sello_manual (id_orden, caracteres, material) VALUES
    (1, 38, 'goma'),
    (3, 45, 'polímero'),
    (5, 28, 'goma');

INSERT INTO sello_automatico (id_orden, tamano, tinta) VALUES
    (2, 'grande', 'negra'),
    (4, 'pequeño', 'color'),
    (6, 'grande', 'color');
