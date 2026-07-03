# Feature Specification: Emisión de Factura Completa

**Feature Branch**: `001-emision-factura-completa`

**Created**: 2026-07-02

**Status**: Draft

**Épica**: E-01 | **Historia**: US-01 | **Puntos**: 5

**Input**: Como comerciante, quiero generar una factura completa (cliente, productos, descuento, IVA y total) en menos de un minuto, para no perder clientes ni generar colas cuando hay alta demanda.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Emisión de Factura con Descuento Automático (Priority: P1)

El comerciante selecciona un cliente existente, agrega uno o más productos (algunos con descuento activo), confirma la venta y recibe una factura completa emitida en menos de 60 segundos. Los descuentos activos de cada producto se aplican automáticamente sin intervención manual.

**Why this priority**: Es el flujo central del negocio. Sin esta capacidad, el comerciante no puede operar y pierde clientes en momentos de alta demanda.

**Independent Test**: Se puede probar de manera aislada registrando un cliente, un producto con descuento y un producto sin descuento, confirmando la venta y verificando que la factura generada contiene todos los datos correctos en menos de 60 segundos.

**Acceptance Scenarios**:

1. **Dado** que el comerciante tiene un cliente seleccionado y al menos un producto en la lista de la factura, **cuando** confirma la venta, **entonces** el sistema emite la factura con los datos del cliente, las líneas de producto (descripción, cantidad, precio unitario, descuento aplicado, subtotal), el IVA calculado y el total en menos de 60 segundos.

2. **Dado** que un producto tiene un descuento activo al momento de ser agregado a la factura, **cuando** el comerciante lo selecciona, **entonces** el descuento se aplica automáticamente en la línea del producto sin que el comerciante lo ingrese manualmente.

3. **Dado** que un producto no tiene ningún descuento activo, **cuando** el comerciante lo agrega a la factura, **entonces** el sistema lo registra con descuento cero y el precio unitario completo.

4. **Dado** que el comerciante tiene varios productos en la factura (con y sin descuento), **cuando** confirma la venta, **entonces** el total refleja la suma de subtotales individuales más el IVA calculado sobre el total con descuentos aplicados.

---

### Edge Cases

- ¿Qué ocurre si el comerciante intenta emitir una factura sin haber seleccionado un cliente?
- ¿Qué ocurre si se intenta confirmar una factura sin productos?
- ¿Qué sucede si un producto tiene precio cero?
- ¿Cómo se comporta el sistema si el descuento es mayor al precio del producto?
- ¿Qué pasa si el proceso de emisión supera los 60 segundos por problemas de infraestructura?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE permitir al comerciante seleccionar un cliente existente para asociarlo a la factura.
- **FR-002**: El sistema DEBE permitir agregar uno o más productos a la factura con su cantidad.
- **FR-003**: El sistema DEBE aplicar automáticamente el descuento activo de cada producto al agregarlo a la factura, sin requerir entrada manual del comerciante.
- **FR-004**: El sistema DEBE calcular el subtotal por línea de producto: `(precio_unitario - descuento) * cantidad`.
- **FR-005**: El sistema DEBE calcular el IVA sobre la base imponible total (suma de subtotales con descuento aplicado).
- **FR-006**: El sistema DEBE calcular el total de la factura: `base_imponible + IVA`.
- **FR-007**: El sistema DEBE emitir la factura completa en un tiempo no mayor a 60 segundos desde que el comerciante confirma la venta.
- **FR-008**: La factura emitida DEBE contener: número de factura, fecha y hora de emisión, datos del cliente (nombre, identificación fiscal), líneas de producto (descripción, cantidad, precio unitario, descuento, subtotal), IVA y total.
- **FR-009**: El sistema DEBE rechazar la emisión de una factura sin cliente seleccionado o sin al menos un producto.
- **FR-010**: El sistema DEBE asignar un número de factura único y secuencial automáticamente.

### Key Entities *(include if feature involves data)*

- **Factura**: Documento principal con número único, fecha/hora, datos del cliente, colección de líneas, base imponible, IVA y total.
- **Cliente**: Entidad con nombre completo, identificación fiscal (RUC/cédula) y dirección. Se asume existente en el catálogo.
- **LineaFactura**: Referencia a producto, cantidad, precio unitario al momento de emisión, descuento aplicado y subtotal calculado.
- **Producto**: Artículo con nombre, precio unitario vigente y referencia a descuento activo (si aplica).
- **Descuento**: Valor (monto fijo o porcentaje) con período de vigencia asociado a un producto.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El comerciante completa la emisión de una factura en menos de 60 segundos desde que confirma la venta, medido en condiciones normales de operación.
- **SC-002**: El 100% de los productos con descuento activo tienen el descuento aplicado automáticamente, sin ninguna entrada manual del comerciante.
- **SC-003**: Los montos de la factura (subtotales, IVA y total) son correctos con precisión de dos decimales, sin errores de redondeo que superen ±0.01 de la unidad monetaria.
- **SC-004**: El 100% de las facturas emitidas tienen un número único; no se producen duplicados bajo carga concurrente.
- **SC-005**: El sistema rechaza el 100% de los intentos de emisión sin cliente o sin productos, informando al comerciante el motivo del rechazo.

## Assumptions

- Los clientes y productos ya existen en el sistema; la gestión del catálogo (altas, bajas, modificaciones) está fuera del alcance de esta historia.
- La tasa de IVA es única y está configurada a nivel del sistema (e.g., 15% en Ecuador); no se contempla IVA diferenciado por producto en esta historia.
- Un descuento activo por producto es un valor único vigente en el momento de emisión; la gestión de múltiples descuentos simultáneos queda fuera del alcance.
- El comerciante ya está autenticado en el sistema antes de iniciar el proceso de emisión.
- El número de factura es generado automáticamente por el sistema en formato secuencial; el comerciante no lo asigna manualmente.
- La moneda es única (moneda local configurada en el sistema).
- El soporte para factura electrónica con firma digital o envío al SRI queda fuera del alcance de esta historia inicial.
- La consulta de una factura ya emitida (`GET /facturas/{id}`) queda fuera del alcance de esta historia inicial; el endpoint existe en el contrato pero no se implementa aún.
- Un producto con `precio_unitario = 0` es válido y se factura con subtotal 0 en su línea; la validación de precio del catálogo (precio > 0) está fuera del alcance de esta historia y corresponde a la gestión de productos.
- El límite de 60 segundos (FR-007) es una expectativa de UX bajo condiciones normales de operación; no se implementan mecanismos de timeout, reintento o circuit-breaker en esta historia. Si la infraestructura degrada la respuesta más allá de ese umbral, el comportamiento es el estándar de Spring Boot (sin manejo especial) y queda fuera de alcance.
