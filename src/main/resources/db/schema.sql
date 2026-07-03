CREATE TABLE IF NOT EXISTS clientes (
    id BIGINT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    identificacion_fiscal VARCHAR(20) NOT NULL,
    direccion VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS descuentos (
    id BIGINT PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    vigencia_desde DATE NOT NULL,
    vigencia_hasta DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS productos (
    id BIGINT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    descuento_id BIGINT REFERENCES descuentos(id)
);

CREATE SEQUENCE IF NOT EXISTS seq_numero_factura START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS facturas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(30) NOT NULL UNIQUE,
    fecha_emision TIMESTAMP NOT NULL,
    cliente_id BIGINT NOT NULL,
    cliente_nombre VARCHAR(255) NOT NULL,
    cliente_identificacion_fiscal VARCHAR(20) NOT NULL,
    cliente_direccion VARCHAR(500),
    base_imponible DECIMAL(12,2) NOT NULL,
    tasa_iva DECIMAL(6,4) NOT NULL,
    iva DECIMAL(12,2) NOT NULL,
    total DECIMAL(12,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS lineas_factura (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    factura_id BIGINT NOT NULL REFERENCES facturas(id),
    producto_id BIGINT NOT NULL,
    descripcion_producto VARCHAR(255) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    descuento_aplicado DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL
);
