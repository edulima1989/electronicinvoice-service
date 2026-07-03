# Quickstart — Validación de US-01: Emisión de Factura Completa

**Feature**: US-01 — `specs/001-emision-factura-completa/`
**Date**: 2026-07-02

Esta guía describe cómo verificar que la feature funciona de extremo a extremo una vez implementada.

## Prerequisitos

- Java 26 instalado y en `PATH`
- Gradle wrapper disponible (`./gradlew`)
- Repositorio clonado y en la rama `001-emision-factura-completa`

## 1. Compilar y ejecutar todos los tests

```bash
./gradlew test jacocoTestReport jacocoTestCoverageVerification
```

**Resultado esperado**:
- Todos los tests pasan (unit, integration, functional).
- Reporte JaCoCo generado en `build/reports/jacoco/test/html/index.html`.
- Cobertura global ≥ 80 % y ≥ 80 % por clase (si no, el build falla).

## 2. Levantar la aplicación localmente

```bash
./gradlew bootRun
```

La aplicación inicia en `http://localhost:8080`. Spring ejecuta `src/main/resources/db/schema.sql` (DDL) y `src/main/resources/db/data.sql` (seed data) al arrancar.

## 3. Verificar escenarios de aceptación vía API

### Escenario 1: Emisión de factura completa con descuento automático

**Dado** un cliente id=1 y productos id=10 (con descuento activo) y id=11 (sin descuento).

```bash
curl -X POST http://localhost:8080/api/v1/facturas \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "lineas": [
      { "productoId": 10, "cantidad": 2 },
      { "productoId": 11, "cantidad": 1 }
    ]
  }'
```

**Resultado esperado** (HTTP 201):
```json
{
  "id": 1,
  "numero": "F-2026-000001",
  "fechaEmision": "2026-07-02T...",
  "cliente": {
    "id": 1,
    "nombre": "Empresa XYZ S.A.",
    "identificacionFiscal": "1790012345001",
    "direccion": "Av. Principal 123, Quito"
  },
  "lineas": [
    {
      "productoId": 10,
      "descripcionProducto": "Laptop Dell XPS 15",
      "cantidad": 2,
      "precioUnitario": 50.00,
      "descuentoAplicado": 8.00,
      "subtotal": 84.00
    },
    {
      "productoId": 11,
      "descripcionProducto": "Mouse Logitech MX",
      "cantidad": 1,
      "precioUnitario": 30.00,
      "descuentoAplicado": 0.00,
      "subtotal": 30.00
    }
  ],
  "baseImponible": 114.00,
  "tasaIva": 0.15,
  "iva": 17.10,
  "total": 131.10
}
```

**Verificaciones**:
- [x] HTTP 201 recibido.
- [x] `descuentoAplicado` del producto 10 es > 0 (descuento aplicado automáticamente — SC-002).
- [x] `descuentoAplicado` del producto 11 es 0 (sin descuento activo).
- [x] `baseImponible = 84.00 + 30.00 = 114.00`.
- [x] `iva = 114.00 * 0.15 = 17.10` (SC-003).
- [x] `total = 114.00 + 17.10 = 131.10`.
- [x] `numero` tiene formato `F-{año}-{secuencia}`.
- [x] Tiempo total de respuesta ≤ 2 s (SC-001 proxy).

### Escenario 2: Consulta de factura (fuera de alcance de US-01)

`GET /api/v1/facturas/{id}` está definido en el contrato OpenAPI pero su implementación
queda fuera del alcance de US-01 (ver tasks.md T035). El endpoint retorna actualmente
`HTTP 501 Not Implemented`. La consulta de facturas se abordará en una historia futura.

### Escenario 3: Rechazo por factura sin cliente (SC-005)

```bash
curl -X POST http://localhost:8080/api/v1/facturas \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 9999,
    "lineas": [{ "productoId": 10, "cantidad": 1 }]
  }'
```

**Resultado esperado** (HTTP 404):
```json
{
  "codigo": "CLIENTE_NO_ENCONTRADO",
  "mensaje": "No se encontró el cliente con id 9999"
}
```

### Escenario 4: Rechazo por factura sin productos (SC-005)

```bash
curl -X POST http://localhost:8080/api/v1/facturas \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": 1,
    "lineas": []
  }'
```

**Resultado esperado** (HTTP 400):
```json
{
  "codigo": "FACTURA_INVALIDA",
  "mensaje": "La factura debe tener al menos un producto"
}
```

## 4. Verificar unicidad de número de factura (SC-004)

Emitir dos facturas consecutivas:

```bash
# Primera factura
curl -X POST http://localhost:8080/api/v1/facturas \
  -H "Content-Type: application/json" \
  -d '{"clienteId": 1, "lineas": [{"productoId": 10, "cantidad": 1}]}'

# Segunda factura
curl -X POST http://localhost:8080/api/v1/facturas \
  -H "Content-Type: application/json" \
  -d '{"clienteId": 1, "lineas": [{"productoId": 11, "cantidad": 1}]}'
```

**Verificación**: los campos `numero` de ambas respuestas deben ser distintos y secuenciales (`F-2026-000001`, `F-2026-000002`).

## 5. Ver reporte de cobertura

Abrir en el navegador:
```
build/reports/jacoco/test/html/index.html
```

**Verificaciones**:
- Cobertura global ≥ 80 %.
- `EmitirFacturaService` cobertura ≥ 80 %.
- `Factura`, `LineaFactura`, `Descuento` cobertura ≥ 80 %.
- Clases generadas por openapi-generator y entidades JPA excluidas del reporte.

## Artefactos de referencia

- Contrato OpenAPI: [`contracts/invoice-api.yaml`](contracts/invoice-api.yaml)
- Modelo de datos: [`data-model.md`](data-model.md)
- Especificación: [`spec.md`](spec.md)
