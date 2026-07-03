# Research: Emisión de Factura Completa

**Feature**: US-01 — `specs/001-emision-factura-completa/`
**Date**: 2026-07-02

## Decisiones Técnicas

---

### 1. Precisión monetaria

**Decision**: Usar `java.math.BigDecimal` con escala 2 y modo de redondeo `RoundingMode.HALF_UP` para todos los cálculos monetarios (precio unitario, descuento, subtotal, IVA, total).

**Rationale**: `double`/`float` tienen errores de punto flotante binario inaceptables en contextos financieros. `BigDecimal` con escala fija garantiza precisión hasta ±0.01 (SC-003). Es el estándar de facto en servicios de facturación en Java.

**Alternatives considered**:
- `long` con centavos implícitos: introduce conversiones propensas a errores en la interfaz REST.
- `double`: descartado por pérdida de precisión (e.g., 0.1 + 0.2 ≠ 0.3 en IEEE 754).

---

### 2. Generación de número de factura único y secuencial

**Decision**: Usar una secuencia de base de datos (`SEQUENCE` SQL) para generar el número de factura. Formato: `F-{año}-{seq:06d}` (e.g., `F-2026-000001`). La secuencia se configura en H2 y será portable a cualquier BD relacional.

**Rationale**: Las secuencias de BD garantizan unicidad bajo carga concurrente sin locks de aplicación (SC-004). La generación en la capa de aplicación con `AtomicLong` fallaría en despliegues multi-instancia.

**Alternatives considered**:
- UUID: no es secuencial ni legible para el comerciante.
- `@GeneratedValue(strategy=SEQUENCE)` de JPA: correcto pero delega el formato al adapter JPA; se prefiere construir el número en el use case a partir del valor de la secuencia para mantener la lógica en Application.

---

### 3. Tipo de descuento (monto fijo vs. porcentaje)

**Decision**: Modelar `Descuento` con dos campos: `tipo: DescuentoTipo` (enum `MONTO_FIJO` / `PORCENTAJE`) y `valor: BigDecimal`. El cálculo del descuento aplicado por unidad se realiza en el dominio:
- `MONTO_FIJO`: `descuentoAplicado = descuento.valor`
- `PORCENTAJE`: `descuentoAplicado = precioUnitario * descuento.valor / 100`

**Rationale**: La spec menciona "descuento" sin especificar el tipo. Soportar ambos tipos desde el inicio no es especulativo (YAGNI) porque ambos son usados de forma estándar en sistemas de facturación; agregarlos después implicaría migración de datos. La lógica está en el dominio (Clean Architecture I).

**Alternatives considered**:
- Solo porcentaje: limita el negocio a descuentos relativos.
- Solo monto fijo: no permite descuentos del tipo "20% off".

---

### 4. openapi-generator — estrategia de generación

**Decision**: Usar el plugin Gradle `org.openapi.generator` con `generatorName = "spring"` y `library = "spring-boot"`. Configuración clave:
- `interfaceOnly = true`: genera solo la interfaz del controlador; el adapter la implementa manualmente.
- `useSpringBoot3 = true` (o `4` cuando esté disponible): compatibilidad con Spring Boot 4.x.
- `sourceFolder = "build/generated/src/main/java"`: excluido de JaCoCo.
- Los DTOs generados se anotan con `@Generated` para exclusión de cobertura.

**Rationale**: `interfaceOnly = true` respeta Clean Architecture: el controlador generado es la interfaz del port de entrada; el `FacturaRestAdapter` la implementa sin código generado incrustado. Esto permite tests con `@WebMvcTest` en el adapter puro.

**Alternatives considered**:
- Generar controlador completo: acopla la implementación al código generado; difícil de testear aisladamente.
- No usar generador (escribir controlador a mano): viola Principio IV (API First).

---

### 5. Configuración JaCoCo con exclusiones

**Decision**: Excluir de cobertura JaCoCo:
- `**/build/generated/**` — DTOs y stubs generados por openapi-generator.
- `**/*Entity.java` — entidades JPA (solo mapeo, sin lógica de negocio).
- `**/*Config.java` — clases de configuración de Spring.
- `**/ElectronicInvoiceServiceApplication.java` — entry point de Spring Boot.

Todas las demás clases de dominio, application y adapters quedan sujetas al umbral ≥ 80 %.

**Rationale**: Las exclusiones cubren código generado o de infraestructura sin lógica de negocio. Excluir lógica de negocio (use cases, domain models) está prohibido por la Constitución (Principio V).

**Alternatives considered**:
- Sin exclusiones: hace inviable alcanzar el umbral en clases generadas.
- Excluir toda la capa infrastructure: violación de Principio V; los adapters JPA y REST tienen lógica de mapeo que sí debe cubrirse.

---

### 6. Organización de scripts de base de datos

**Decision**: Ubicar los scripts de inicialización de H2 en `src/main/resources/db/`:
- `schema.sql` — DDL completo (CREATE TABLE, CREATE SEQUENCE) con `IF NOT EXISTS` para idempotencia.
- `data.sql` — DML con datos semilla (clientes, productos, descuentos de prueba).

Referenciarlos en `application.properties` con:
```
spring.sql.init.schema-locations=classpath:db/schema.sql
spring.sql.init.data-locations=classpath:db/data.sql
spring.jpa.hibernate.ddl-auto=none
```

La DDL se gestiona explícitamente por script; Hibernate no genera ni modifica tablas.

**Rationale**: Separar schema y datos en un subdirectorio `db/` evita colisiones con los nombres predeterminados de Spring (`schema.sql`, `data.sql` en el classpath raíz) cuando existen múltiples bases de datos o perfiles. Tener el DDL explícito en `schema.sql` es la práctica recomendada para equipos que gestionan migraciones manualmente y facilita la transición a Flyway/Liquibase en producción sin cambios de código.

**Alternatives considered**:
- `data.sql` en raíz del classpath: Spring lo detecta automáticamente pero no permite separar lógicamente schema de datos; más difícil de mantener con múltiples perfiles.
- `ddl-auto=create-drop`: Hibernate genera el DDL, pero no es portable a scripts de migración y no permite definir secuencias personalizadas para el número de factura.

---

### 7. Snapshot de datos en la línea de factura

**Decision**: Guardar en `LineaFactura` los valores al momento de emisión (`precioUnitario`, `descripcionProducto`, `descuentoAplicado`) como campos propios, no como referencias al catálogo.

**Rationale**: Los precios y descuentos del catálogo pueden cambiar; la factura emitida es inmutable. Es un requisito implícito de integridad documental estándar en sistemas de facturación (FR-008 exige datos completos en la factura).

**Alternatives considered**:
- Referencia FK al catálogo: la factura cambiaría si el producto cambia de precio.
