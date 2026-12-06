CREATE DATABASE IF NOT EXISTS fotolumen_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE fotolumen_db;

-- Tabla padre: Clientes del estudio fotografico
CREATE TABLE IF NOT EXISTS clientes (
                                        codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    PRIMARY KEY (codigo)
    );

-- Tabla hija: Reservas fotograficas (Estrategia Single Table Inheritance)
CREATE TABLE IF NOT EXISTS reservas_foto (
                                             codigo VARCHAR(10) NOT NULL,
    codigo_cliente VARCHAR(10) NOT NULL,
    tipo_servicio VARCHAR(20) NOT NULL,
    fecha_sesion DATE NOT NULL,
    valor_base INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    -- Campos especificos de RETRATO
    cantidad_personas INT NULL,
    incluye_maquillaje BOOLEAN NULL,
    -- Campos especificos de PRODUCTO
    cantidad_productos INT NULL,
    fondo_personalizado BOOLEAN NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_reserva_cliente
    FOREIGN KEY (codigo_cliente) REFERENCES clientes(codigo)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

-- Datos iniciales de prueba para verificar carga desde JavaFX
INSERT IGNORE INTO clientes (codigo, nombre, correo) VALUES
('ENT-0001', 'Camila Rojas', 'camila.rojas@correo.cl'),
('ENT-0002', 'Estudio Creativo Sur', 'contacto@estudiosur.cl');

INSERT IGNORE INTO reservas_foto (
    codigo, codigo_cliente, tipo_servicio, fecha_sesion, valor_base, estado,
    cantidad_personas, incluye_maquillaje, cantidad_productos, fondo_personalizado
) VALUES
('RES-0001', 'ENT-0001', 'RETRATO', '2026-12-15', 45000, 'CONFIRMADA', 3, TRUE, NULL, NULL),
('RES-0002', 'ENT-0002', 'PRODUCTO', '2026-12-18', 60000, 'PENDIENTE', NULL, NULL, 12, TRUE);