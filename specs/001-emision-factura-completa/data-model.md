# Data Model: Emisión de Factura Completa

**Feature**: US-01 — `specs/001-emision-factura-completa/`
**Date**: 2026-07-02

## Domain Model (Capa `domain/model`)

Estas clases viven en el paquete `org.ups.electronicinvoice.domain.model`. No tienen anotaciones de framework.

---

### Factura

Documento principal inmutable una vez emitido.

| Campo | Tipo | Reglas de validación |
|-------|------|---------------------|
| `id` | `Long` | Auto-generado por BD |
| `numero` | `String` | Único, formato `F-{año}-{seq:06d}`, no nulo |
| `fechaEmision` | `LocalDateTime` | Fijado en el momento de emisión, no nulo |
| `cliente` | `Cliente` | No nulo; snapshot al momento de emisión |
| `lineas` | `List<LineaFactura>` | No vacío; mínimo 1 elemento |
| `baseImponible` | `BigDecimal` | Suma de `LineaFactura.subtotal`; escala 2, ≥ 0 |
| `tasaIva` | `BigDecimal` | Configurada a nivel sistema (e.g., `0.15`); escala 4 |
| `iva` | `BigDecimal` | `baseImponible * tasaIva`, escala 2, `HALF_UP` |
| `total` | `BigDecimal` | `baseImponible + iva`, escala 2 |

**Invariantes**:
- `lineas` no puede estar vacía (lanzar `FacturaInvalidaException` si se intenta crear sin líneas).
- `total == baseImponible + iva` (calculado en constructor/factory; no exponer setter).
- El número de factura es asignado por el use case antes de persistir; el dominio lo recibe, no lo genera.

---

### LineaFactura

Línea inmutable de un producto dentro de una factura. Los valores del catálogo se copian como snapshot.

| Campo | Tipo | Reglas de validación |
|-------|------|---------------------|
| `productoId` | `Long` | Referencia al catálogo; no nulo |
| `descripcionProducto` | `String` | Snapshot del nombre al momento de emisión; no nulo |
| `cantidad` | `Integer` | ≥ 1 |
| `precioUnitario` | `BigDecimal` | Snapshot del precio al momento de emisión; > 0 |
| `descuentoAplicado` | `BigDecimal` | ≥ 0; ≤ `precioUnitario`; calculado a partir del `Descuento` activo |
| `subtotal` | `BigDecimal` | `(precioUnitario - descuentoAplicado) * cantidad`; escala 2, `HALF_UP` |

**Invariantes**:
- `descuentoAplicado` ≤ `precioUnitario` (descuento no puede exceder el precio; lanzar `FacturaInvalidaException`).
- `subtotal` ≥ 0.

---

### Cliente

Snapshot de los datos del cliente al momento de emisión (no referencia FK mutable).

| Campo | Tipo | Reglas de validación |
|-------|------|---------------------|
| `id` | `Long` | No nulo |
| `nombre` | `String` | No nulo, no vacío |
| `identificacionFiscal` | `String` | No nulo; RUC (13 dígitos) o cédula (10 dígitos) |
| `direccion` | `String` | Opcional; puede ser `null` |

---

### Producto

Lectura del catálogo para construir las líneas de la factura. No se persiste como parte de la factura; sus datos relevantes se copian en `LineaFactura`.

| Campo | Tipo | Reglas de validación |
|-------|------|---------------------|
| `id` | `Long` | No nulo |
| `nombre` | `String` | No nulo, no vacío |
| `precioUnitario` | `BigDecimal` | > 0 |
| `descuentoActivo` | `Descuento` | Nullable; si `null`, descuento aplicado = 0 |

---

### Descuento

Descuento activo asociado a un producto. Determina cuánto se reduce el precio unitario.

| Campo | Tipo | Reglas de validación |
|-------|------|---------------------|
| `id` | `Long` | No nulo |
| `tipo` | `DescuentoTipo` | `MONTO_FIJO` o `PORCENTAJE`; no nulo |
| `valor` | `BigDecimal` | > 0; si `PORCENTAJE`, rango (0, 100] |
| `vigenciaDesde` | `LocalDate` | No nulo |
| `vigenciaHasta` | `LocalDate` | No nulo; ≥ `vigenciaDesde` |

**Regla de cálculo** (evaluada en dominio):
- `MONTO_FIJO`: `descuentoAplicado = min(valor, precioUnitario)` — protección contra descuento > precio.
- `PORCENTAJE`: `descuentoAplicado = precioUnitario * valor / 100` (escala 2, `HALF_UP`).

Un descuento está activo si `LocalDate.now()` está en `[vigenciaDesde, vigenciaHasta]`.

---

### Enumeraciones

**DescuentoTipo**
```
MONTO_FIJO   — Descuento en unidad monetaria
PORCENTAJE   — Descuento como porcentaje del precio unitario
```

---

## Application Ports

### Ports de entrada (`application/port/in`)

**EmitirFacturaUseCase** — interfaz del use case principal

```
interface EmitirFacturaUseCase {
    Factura emitir(EmitirFacturaCommand command)
}
```

**EmitirFacturaCommand** — datos de entrada al use case

| Campo | Tipo |
|-------|------|
| `clienteId` | `Long` |
| `lineas` | `List<LineaCommand>` |

**LineaCommand**

| Campo | Tipo |
|-------|------|
| `productoId` | `Long` |
| `cantidad` | `Integer` |

### Ports de salida (`application/port/out`)

**BuscarClientePort**
```
interface BuscarClientePort {
    Optional<Cliente> buscarPorId(Long clienteId)
}
```

**BuscarProductoPort**
```
interface BuscarProductoPort {
    Optional<Producto> buscarPorId(Long productoId)
}
```

**GuardarFacturaPort**
```
interface GuardarFacturaPort {
    Factura guardar(Factura factura)
    String generarNumeroFactura()   // delega a secuencia BD
}
```

---

## JPA Entity Mapping (Capa `infrastructure/adapter/out/jpa/entity`)

Las entidades JPA son independientes del modelo de dominio. El adapter JPA hace el mapeo explícito.

| Entidad JPA | Tabla BD | Notas |
|-------------|----------|-------|
| `FacturaEntity` | `facturas` | `numero` con constraint `UNIQUE` |
| `LineaFacturaEntity` | `lineas_factura` | FK a `facturas.id`; cascade ALL |
| `ClienteEntity` | `clientes` | Tabla de catálogo; solo lectura desde esta feature |
| `ProductoEntity` | `productos` | Tabla de catálogo; solo lectura desde esta feature |
| `DescuentoEntity` | `descuentos` | FK a `productos.id`; eager loaded con producto |

**Relaciones**:
- `FacturaEntity` 1→N `LineaFacturaEntity` (cascade ALL, orphanRemoval)
- `ProductoEntity` 0..1→1 `DescuentoEntity` (nullable, eager)
- `FacturaEntity` almacena snapshot del cliente como campos propios (no FK mutable a `clientes`)

---

## Excepciones de Dominio (`domain/exception`)

| Excepción | Cuándo se lanza |
|-----------|----------------|
| `FacturaInvalidaException` | Factura sin cliente, sin líneas, descuento > precio, cantidad < 1 |
| `ProductoNoEncontradoException` | `BuscarProductoPort` no encuentra el producto solicitado |
| `ClienteNoEncontradoException` | `BuscarClientePort` no encuentra el cliente solicitado |
