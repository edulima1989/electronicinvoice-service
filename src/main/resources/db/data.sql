INSERT INTO clientes (id, nombre, identificacion_fiscal, direccion) VALUES (1, 'Empresa XYZ S.A.', '1790012345001', 'Av. Principal 123, Quito');

INSERT INTO descuentos (id, tipo, valor, vigencia_desde, vigencia_hasta) VALUES (1, 'PORCENTAJE', 16.00, '2026-01-01', '2026-12-31');

INSERT INTO productos (id, nombre, precio_unitario, descuento_id) VALUES (10, 'Laptop Dell XPS 15', 50.00, 1);
INSERT INTO productos (id, nombre, precio_unitario, descuento_id) VALUES (11, 'Mouse Logitech MX', 30.00, NULL);
