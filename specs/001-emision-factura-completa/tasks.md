---
description: "Task list for US-01 — Emisión de Factura Completa"
---

# Tasks: Emisión de Factura Completa (US-01 · E-01)

**Input**: Design documents from `specs/001-emision-factura-completa/`

**Prerequisites**: plan.md ✅ | spec.md ✅ | research.md ✅ | data-model.md ✅ | contracts/ ✅

**BDD Rule (NON-NEGOTIABLE)**: Tests MUST be written BEFORE the corresponding production code and MUST fail
(Red) before implementation makes them pass (Green). Each Red checkpoint below marks this boundary.

**Format**: `[ID] [P?] [Story?] Description — file path`
- `[P]` = parallelizable (independent files, no incomplete dependencies)
- `[US1]` = belongs to User Story 1

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Build configuration, OpenAPI contract, application properties, and DB initialization scripts.

- [X] T001 Configure `build.gradle` — add `org.openapi.generator` plugin (`generatorName="spring"`, `library="spring-boot"`, `interfaceOnly=true`, input `src/main/resources/openapi/invoice-api.yaml`, output dir `build/generated/`); add JaCoCo plugin with line coverage thresholds ≥ 80 % per-class and global; exclude from JaCoCo: `build/generated/**`, `**/*Entity.java`, `**/*Config.java`, `**/ElectronicInvoiceServiceApplication.java`; wire `openApiGenerate` before `compileJava`; add `build/generated/` to main source set
- [X] T002 [P] Copy OpenAPI contract — copy `specs/001-emision-factura-completa/contracts/invoice-api.yaml` to `src/main/resources/openapi/invoice-api.yaml`
- [X] T003 [P] Configure `src/main/resources/application.properties` — H2 datasource (`spring.datasource.url=jdbc:h2:mem:invoicedb`), `spring.jpa.hibernate.ddl-auto=none`, `spring.sql.init.mode=always`, `spring.sql.init.schema-locations=classpath:db/schema.sql`, `spring.sql.init.data-locations=classpath:db/data.sql`, `spring.jpa.show-sql=true`, `spring.h2.console.enabled=true`, IVA rate `factura.tasa-iva=0.15`
- [X] T004 [P] Create `src/main/resources/db/schema.sql` — DDL completo con `IF NOT EXISTS`: `CREATE TABLE IF NOT EXISTS clientes (id BIGINT PRIMARY KEY, nombre VARCHAR(255) NOT NULL, identificacion_fiscal VARCHAR(20) NOT NULL, direccion VARCHAR(500))`, `CREATE TABLE IF NOT EXISTS descuentos (id BIGINT PRIMARY KEY, tipo VARCHAR(20) NOT NULL, valor DECIMAL(12,2) NOT NULL, vigencia_desde DATE NOT NULL, vigencia_hasta DATE NOT NULL)`, `CREATE TABLE IF NOT EXISTS productos (id BIGINT PRIMARY KEY, nombre VARCHAR(255) NOT NULL, precio_unitario DECIMAL(12,2) NOT NULL, descuento_id BIGINT REFERENCES descuentos(id))`, `CREATE SEQUENCE IF NOT EXISTS seq_numero_factura START WITH 1 INCREMENT BY 1`, `CREATE TABLE IF NOT EXISTS facturas (id BIGINT AUTO_INCREMENT PRIMARY KEY, numero VARCHAR(30) NOT NULL UNIQUE, fecha_emision TIMESTAMP NOT NULL, cliente_id BIGINT NOT NULL, cliente_nombre VARCHAR(255) NOT NULL, cliente_identificacion_fiscal VARCHAR(20) NOT NULL, cliente_direccion VARCHAR(500), base_imponible DECIMAL(12,2) NOT NULL, tasa_iva DECIMAL(6,4) NOT NULL, iva DECIMAL(12,2) NOT NULL, total DECIMAL(12,2) NOT NULL)`, `CREATE TABLE IF NOT EXISTS lineas_factura (id BIGINT AUTO_INCREMENT PRIMARY KEY, factura_id BIGINT NOT NULL REFERENCES facturas(id), producto_id BIGINT NOT NULL, descripcion_producto VARCHAR(255) NOT NULL, cantidad INT NOT NULL, precio_unitario DECIMAL(12,2) NOT NULL, descuento_aplicado DECIMAL(12,2) NOT NULL, subtotal DECIMAL(12,2) NOT NULL)`
- [X] T005 [P] Create `src/main/resources/db/data.sql` — DML seed: `INSERT INTO clientes VALUES (1, 'Empresa XYZ S.A.', '1790012345001', 'Av. Principal 123, Quito')`, `INSERT INTO descuentos VALUES (1, 'PORCENTAJE', 16.00, '2026-01-01', '2026-12-31')`, `INSERT INTO productos VALUES (10, 'Laptop Dell XPS 15', 50.00, 1)`, `INSERT INTO productos VALUES (11, 'Mouse Logitech MX', 30.00, NULL)`

**Checkpoint**: `./gradlew compileJava` y `./gradlew openApiGenerate` completan sin errores.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Esqueleto de paquetes, enumeraciones, excepciones de dominio y modelos de dominio vacíos.
Los modelos se crean aquí para que los tests BDD puedan compilar antes de que exista la lógica de negocio.

**⚠️ CRÍTICO**: Nada de US-01 puede comenzar hasta que esta fase esté completa.

- [X] T006 Create package skeleton — crear directorios vacíos (con `.gitkeep`): `src/main/java/org/ups/electronicinvoice/domain/{model,exception}`, `src/main/java/org/ups/electronicinvoice/application/{port/{in,out},usecase}`, `src/main/java/org/ups/electronicinvoice/infrastructure/{adapter/{in/rest,out/jpa/entity},config}` y los mismos mirrors bajo `src/test/java/org/ups/electronicinvoice/`
- [X] T007 [P] Create `DescuentoTipo` enum — `src/main/java/org/ups/electronicinvoice/domain/model/DescuentoTipo.java` con valores `MONTO_FIJO`, `PORCENTAJE`
- [X] T008 [P] Create domain exceptions — `src/main/java/org/ups/electronicinvoice/domain/exception/FacturaInvalidaException.java` (extends RuntimeException, all-args constructor con String mensaje), `ClienteNoEncontradoException.java`, `ProductoNoEncontradoException.java` (misma estructura)
- [X] T009 [P] Create skeleton `Descuento` — `src/main/java/org/ups/electronicinvoice/domain/model/Descuento.java`: campos `id`, `tipo` (DescuentoTipo), `valor`, `vigenciaDesde`, `vigenciaHasta`; all-args constructor + getters; stub `public BigDecimal calcularDescuentoAplicado(BigDecimal precioUnitario) { throw new UnsupportedOperationException(); }`; stub `public boolean estaActivo() { throw new UnsupportedOperationException(); }`
- [X] T010 [P] Create skeleton `Cliente` — `src/main/java/org/ups/electronicinvoice/domain/model/Cliente.java`: campos `id`, `nombre`, `identificacionFiscal`, `direccion`; all-args constructor + getters; sin setters (inmutable)
- [X] T011 [P] Create skeleton `Producto` — `src/main/java/org/ups/electronicinvoice/domain/model/Producto.java`: campos `id`, `nombre`, `precioUnitario`, `descuentoActivo` (nullable `Descuento`); all-args constructor + getters
- [X] T012 Create skeleton `LineaFactura` — `src/main/java/org/ups/electronicinvoice/domain/model/LineaFactura.java`: campos `productoId`, `descripcionProducto`, `cantidad`, `precioUnitario`, `descuentoAplicado`, `subtotal`; all-args constructor + getters; stub `public static LineaFactura crearDesde(Producto producto, Integer cantidad) { throw new UnsupportedOperationException(); }`; depende de T009–T011
- [X] T013 Create skeleton `Factura` — `src/main/java/org/ups/electronicinvoice/domain/model/Factura.java`: campos `id`, `numero`, `fechaEmision`, `cliente`, `lineas`, `baseImponible`, `tasaIva`, `iva`, `total`; all-args constructor + getters; stub `public static Factura emitir(String numero, Cliente cliente, List<LineaFactura> lineas, BigDecimal tasaIva) { throw new UnsupportedOperationException(); }`; depende de T010, T012

**Checkpoint**: `./gradlew compileJava` pasa. Todos los modelos compilan sin lógica de negocio.

---

## Phase 3: User Story 1 — Emisión de Factura con Descuento Automático (P1) 🎯 MVP

**Goal**: El comerciante emite una factura completa con descuentos automáticos, IVA y total en < 60 s vía `POST /api/v1/facturas`.

**Independent Test**: `POST /api/v1/facturas` con clienteId=1, lineas=[{productoId:10, cantidad:2}, {productoId:11, cantidad:1}] → HTTP 201, `descuentoAplicado>0` en producto 10, `baseImponible=84.00`, `iva=12.60`, `total=96.60`.

---

### BDD Tests — Domain Unit (escribir PRIMERO, deben FALLAR)

> ⛔ **RED CHECKPOINT #1**: Escribir los tests antes de implementar la lógica. Verificar que `./gradlew test` FALLA.

- [X] T014 [P] [US1] Write `FacturaTest.java` — `src/test/java/org/ups/electronicinvoice/domain/model/FacturaTest.java`:
  BDD escenarios con JUnit 5 `@DisplayName` y `@Nested`:
  - **Dado** cliente y 2 líneas: línea 1 = producto con descuento PORCENTAJE 16%, precioUnitario=50.00, cantidad=2 (subtotal=84.00); línea 2 = producto sin descuento, precioUnitario=30.00, cantidad=1 (subtotal=30.00), **cuando** `Factura.emitir(numero, cliente, lineas, tasaIva=0.15)`, **entonces** `baseImponible=114.00`, `iva=17.10`, `total=131.10`
  - **Dado** lista vacía de líneas, **cuando** `Factura.emitir(...)`, **entonces** lanza `FacturaInvalidaException`
  - **Dado** `Descuento` tipo `PORCENTAJE` valor=16, precioUnitario=50.00, **cuando** `calcularDescuentoAplicado(50.00)`, **entonces** retorna `8.00`
  - **Dado** `Descuento` tipo `MONTO_FIJO` valor=5.00, precioUnitario=30.00, **cuando** `calcularDescuentoAplicado(30.00)`, **entonces** retorna `5.00`
  - **Dado** `Descuento` tipo `MONTO_FIJO` valor=60.00 mayor al precio, **cuando** `calcularDescuentoAplicado(30.00)`, **entonces** retorna `30.00` (capped)
  - **Dado** producto sin descuento activo (`descuentoActivo=null`), **cuando** `LineaFactura.crearDesde(producto, 1)`, **entonces** `descuentoAplicado=0.00`, `subtotal=30.00`

- [X] T015 [P] [US1] Write `EmitirFacturaServiceTest.java` — `src/test/java/org/ups/electronicinvoice/application/usecase/EmitirFacturaServiceTest.java`:
  Usar Mockito `@Mock` para `BuscarClientePort`, `BuscarProductoPort`, `GuardarFacturaPort`; `@InjectMocks EmitirFacturaService`:
  - **Dado** command con clienteId=1, lineas=[{productoId:10, cantidad:2}]; mocks retornan cliente y producto válidos, **cuando** `emitir(command)`, **entonces** `BuscarClientePort.buscarPorId(1)` invocado 1 vez, `GuardarFacturaPort.guardar(any())` invocado 1 vez con `Factura` no nula
  - **Dado** `BuscarClientePort.buscarPorId(9999)` retorna `Optional.empty()`, **cuando** `emitir(command)`, **entonces** lanza `ClienteNoEncontradoException`
  - **Dado** `BuscarProductoPort.buscarPorId(99)` retorna `Optional.empty()`, **cuando** `emitir(command)`, **entonces** lanza `ProductoNoEncontradoException`

> ⛔ Verificar RED: `./gradlew test --tests "*.domain.*" --tests "*.application.*"` debe FALLAR (stubs lanzan `UnsupportedOperationException`).

---

### Domain Implementation (Green para RED #1)

- [X] T016 [US1] Implement `Descuento` logic — `src/main/java/org/ups/electronicinvoice/domain/model/Descuento.java`:
  - `estaActivo()`: retorna `!LocalDate.now().isBefore(vigenciaDesde) && !LocalDate.now().isAfter(vigenciaHasta)`
  - `calcularDescuentoAplicado(BigDecimal precioUnitario)`: `PORCENTAJE → precioUnitario.multiply(valor).divide(BigDecimal.valueOf(100), 2, HALF_UP)`; `MONTO_FIJO → valor.min(precioUnitario)` (protección descuento > precio)
- [X] T017 [US1] Implement `LineaFactura.crearDesde` — `src/main/java/org/ups/electronicinvoice/domain/model/LineaFactura.java`:
  validar `cantidad ≥ 1` (lanzar `FacturaInvalidaException`); si `producto.getDescuentoActivo() != null && descuento.estaActivo()` → `descuentoAplicado = descuento.calcularDescuentoAplicado(precio)`, si no → `ZERO`; `subtotal = (precioUnitario.subtract(descuentoAplicado)).multiply(BigDecimal.valueOf(cantidad)).setScale(2, HALF_UP)`; depende de T016
- [X] T018 [US1] Implement `Factura.emitir` — `src/main/java/org/ups/electronicinvoice/domain/model/Factura.java`:
  validar `lineas != null && !lineas.isEmpty()` (lanzar `FacturaInvalidaException`); `baseImponible = sum(lineas.subtotal).setScale(2, HALF_UP)`; `iva = baseImponible.multiply(tasaIva).setScale(2, HALF_UP)`; `total = baseImponible.add(iva)`; retornar nueva `Factura` con `fechaEmision=LocalDateTime.now()`; depende de T017

> ✅ Verificar GREEN: `./gradlew test --tests "org.ups.electronicinvoice.domain.*"` debe pasar.

---

### Application Ports & Use Case

- [X] T019 [P] [US1] Create port `EmitirFacturaUseCase` + commands — `src/main/java/org/ups/electronicinvoice/application/port/in/EmitirFacturaUseCase.java` (interface: `Factura emitir(EmitirFacturaCommand command)`), `EmitirFacturaCommand.java` (record o clase inmutable: `Long clienteId`, `List<LineaCommand> lineas`), `LineaCommand.java` (record: `Long productoId`, `Integer cantidad`)
- [X] T020 [P] [US1] Create port `BuscarClientePort` — `src/main/java/org/ups/electronicinvoice/application/port/out/BuscarClientePort.java` (interface: `Optional<Cliente> buscarPorId(Long clienteId)`)
- [X] T021 [P] [US1] Create port `BuscarProductoPort` — `src/main/java/org/ups/electronicinvoice/application/port/out/BuscarProductoPort.java` (interface: `Optional<Producto> buscarPorId(Long productoId)`)
- [X] T022 [P] [US1] Create port `GuardarFacturaPort` — `src/main/java/org/ups/electronicinvoice/application/port/out/GuardarFacturaPort.java` (interface: `Factura guardar(Factura factura)`, `String generarNumeroFactura()`)
- [X] T023 [US1] Create `EmitirFacturaService` — `src/main/java/org/ups/electronicinvoice/application/usecase/EmitirFacturaService.java`:
  implementa `EmitirFacturaUseCase`; constructor inyecta `BuscarClientePort`, `BuscarProductoPort`, `GuardarFacturaPort`;
  `emitir(command)`: 1) buscar cliente → `ClienteNoEncontradoException` si vacío; 2) por cada `LineaCommand` buscar producto → `ProductoNoEncontradoException` si vacío, crear `LineaFactura.crearDesde(producto, cantidad)`; 3) `numero = guardarFacturaPort.generarNumeroFactura()`; 4) `factura = Factura.emitir(numero, cliente, lineas, tasaIva)`; 5) retornar `guardarFacturaPort.guardar(factura)`;
  inyectar `tasaIva` como `@Value("${factura.tasa-iva}")` → nota: usar setter injection o pasar como parámetro del constructor; depende de T019–T022

> ✅ Verificar GREEN: `./gradlew test --tests "org.ups.electronicinvoice.application.*"` debe pasar.

---

### BDD Tests — Integration JPA (escribir PRIMERO, deben FALLAR)

> ⛔ **RED CHECKPOINT #2**: Escribir antes de implementar adapters JPA.

- [X] T024 [P] [US1] Write `ClienteJpaAdapterIT.java` — `src/test/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/ClienteJpaAdapterIT.java`:
  `@DataJpaTest`; usa `@Sql({"/db/schema.sql", "/db/data.sql"})` para inicializar BD;
  - **Dado** cliente id=1 en BD, **cuando** `adapter.buscarPorId(1)`, **entonces** `Optional` con `nombre="Empresa XYZ S.A."`
  - **Dado** id=9999, **cuando** `adapter.buscarPorId(9999)`, **entonces** `Optional.empty()`

- [X] T025 [P] [US1] Write `ProductoJpaAdapterIT.java` — `src/test/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/ProductoJpaAdapterIT.java`:
  `@DataJpaTest` + `@Sql({"/db/schema.sql", "/db/data.sql"})`;
  - **Dado** producto id=10 con descuento activo, **cuando** `adapter.buscarPorId(10)`, **entonces** `Optional` con `descuentoActivo.tipo = PORCENTAJE`
  - **Dado** producto id=11 sin descuento, **cuando** `adapter.buscarPorId(11)`, **entonces** `Optional` con `descuentoActivo = null`

- [X] T026 [P] [US1] Write `FacturaJpaAdapterIT.java` — `src/test/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/FacturaJpaAdapterIT.java`:
  `@DataJpaTest` + `@Sql({"/db/schema.sql", "/db/data.sql"})`;
  - **Dado** objeto `Factura` válido (construido manualmente con cliente y líneas), **cuando** `adapter.guardar(factura)`, **entonces** retorna `Factura` con `id != null`
  - **Dado** dos llamadas a `adapter.generarNumeroFactura()`, **cuando** se comparan, **entonces** son distintos y cumplen regex `F-\d{4}-\d{6}`

> ⛔ Verificar RED: `./gradlew test --tests "*.infrastructure.adapter.out.*"` debe FALLAR.

---

### Infrastructure — JPA Adapters (Green para RED #2)

- [X] T027 [P] [US1] Create JPA entities `ClienteEntity`, `ProductoEntity`, `DescuentoEntity` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/entity/ClienteEntity.java` (`@Entity @Table(name="clientes")`, `@Id`, campos mapeados), `ProductoEntity.java` (`@OneToOne(fetch=EAGER, optional=true) @JoinColumn(name="descuento_id") DescuentoEntity descuento`), `DescuentoEntity.java` (`@Enumerated(EnumType.STRING) DescuentoTipo tipo`); Lombok `@Data` permitido en entities
- [X] T028 [US1] Create JPA entities `FacturaEntity`, `LineaFacturaEntity` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/entity/FacturaEntity.java` (`@Column(unique=true) String numero`, campos inline de cliente como `clienteId`, `clienteNombre`, etc., `@OneToMany(cascade=ALL, orphanRemoval=true, mappedBy="factura") List<LineaFacturaEntity>`), `LineaFacturaEntity.java` (`@ManyToOne @JoinColumn(name="factura_id") FacturaEntity factura`); depende de T027
- [X] T029 [P] [US1] Create Spring Data JPA repository interfaces — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/ClienteJpaRepository.java` (`JpaRepository<ClienteEntity, Long>`), `ProductoJpaRepository.java` (`JpaRepository<ProductoEntity, Long>`), `FacturaJpaRepository.java` (`JpaRepository<FacturaEntity, Long>`)
- [X] T030 [P] [US1] Create `ClienteJpaAdapter` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/ClienteJpaAdapter.java`: implements `BuscarClientePort`; `buscarPorId(id)` → `repository.findById(id).map(this::toDomain)` donde `toDomain` mapea `ClienteEntity → Cliente`; depende de T027, T029
- [X] T031 [P] [US1] Create `ProductoJpaAdapter` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/ProductoJpaAdapter.java`: implements `BuscarProductoPort`; mapear `ProductoEntity → Producto`, `DescuentoEntity → Descuento` (null-safe); depende de T027, T029
- [X] T032 [US1] Create `FacturaJpaAdapter` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/FacturaJpaAdapter.java`: implements `GuardarFacturaPort`; `generarNumeroFactura()`: usar `EntityManager.createNativeQuery("VALUES NEXT VALUE FOR seq_numero_factura")` para H2 y construir `String.format("F-%d-%06d", LocalDate.now().getYear(), seq)`; `guardar(factura)`: mapear `Factura → FacturaEntity` (incluyendo líneas), `repository.save(entity)`, mapear result de vuelta a `Factura`; depende de T028, T029

> ✅ Verificar GREEN: `./gradlew test --tests "*.infrastructure.adapter.out.*"` debe pasar.

---

### BDD Tests — REST Integration (escribir PRIMERO, deben FALLAR)

> ⛔ **RED CHECKPOINT #3**: Escribir antes de implementar el adapter REST.

- [X] T033 [P] [US1] Write `FacturaRestAdapterIT.java` — `src/test/java/org/ups/electronicinvoice/infrastructure/adapter/in/rest/FacturaRestAdapterIT.java`:
  `@WebMvcTest(FacturaRestAdapter.class)` + `@MockBean EmitirFacturaUseCase`;
  - **Dado** request JSON válido `{"clienteId":1,"lineas":[{"productoId":10,"cantidad":2}]}`, mock retorna `Factura` válida, **cuando** `POST /api/v1/facturas`, **entonces** HTTP 201, body contiene `numero`, `total`, `lineas[0].descuentoAplicado`
  - **Dado** mock lanza `ClienteNoEncontradoException`, **cuando** `POST /api/v1/facturas`, **entonces** HTTP 404 body `{"codigo":"CLIENTE_NO_ENCONTRADO",...}`
  - **Dado** mock lanza `FacturaInvalidaException`, **cuando** `POST /api/v1/facturas`, **entonces** HTTP 400 body `{"codigo":"FACTURA_INVALIDA",...}`

> ⛔ Verificar RED: `./gradlew test --tests "*.infrastructure.adapter.in.*"` debe FALLAR.

---

### Infrastructure — REST Adapter & Wiring (Green para RED #3)

- [X] T034 [US1] Run openapi-generator — `./gradlew openApiGenerate`; verificar que se generó la interfaz `FacturasApi` (o `FacturasApiDelegate`) y los DTOs `EmitirFacturaRequest`, `LineaRequest`, `FacturaResponse`, `LineaResponse`, `ClienteSnapshot`, `ErrorResponse` en `build/generated/`; verificar que los campos monetarios (`baseImponible`, `tasaIva`, `iva`, `total`, `precioUnitario`, `descuentoAplicado`, `subtotal`) se generaron como `java.math.BigDecimal` (contrato usa `type: string, format: number`, convención reconocida por el generador Java para `BigDecimal`), no `String` ni `Double`
- [X] T035 [US1] Create `FacturaRestAdapter` — `src/main/java/org/ups/electronicinvoice/infrastructure/adapter/in/rest/FacturaRestAdapter.java`:
  implements la interfaz generada; `@RestController`; constructor inyecta `EmitirFacturaUseCase`;
  `emitirFactura(EmitirFacturaRequest req)`: mapear `req → EmitirFacturaCommand`, llamar `useCase.emitir(cmd)`, mapear `Factura → FacturaResponse`, retornar `ResponseEntity.status(HttpStatus.CREATED).body(response)`;
  `obtenerFactura(Long id)`: retornar `ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build()` (out of scope US-01)
- [X] T036 [US1] Create `GlobalExceptionHandler` — `src/main/java/org/ups/electronicinvoice/infrastructure/config/GlobalExceptionHandler.java`:
  `@RestControllerAdvice`; `@ExceptionHandler(ClienteNoEncontradoException.class)` → `ResponseEntity` HTTP 404 con `ErrorResponse(codigo="CLIENTE_NO_ENCONTRADO", mensaje=e.getMessage(), timestamp=now())`; igual para `ProductoNoEncontradoException` → 404; `FacturaInvalidaException` → 400 `FACTURA_INVALIDA`
- [X] T037 [US1] Create `ApplicationConfig` — `src/main/java/org/ups/electronicinvoice/infrastructure/config/ApplicationConfig.java`:
  `@Configuration`; `@Bean EmitirFacturaUseCase emitirFacturaUseCase(BuscarClientePort buscarClientePort, BuscarProductoPort buscarProductoPort, GuardarFacturaPort guardarFacturaPort)` → `new EmitirFacturaService(buscarClientePort, buscarProductoPort, guardarFacturaPort)`; nota: `tasaIva` debe inyectarse en `EmitirFacturaService` via `@Value` en el bean o como parámetro del constructor

> ✅ Verificar GREEN: `./gradlew test --tests "*.infrastructure.adapter.in.*"` debe pasar.

---

### BDD Tests — Functional End-to-End (escribir PRIMERO, deben FALLAR hasta implementación completa)

> ⛔ **RED CHECKPOINT #4**: Escribir antes del build completo.

- [X] T038 [US1] Write `EmitirFacturaFT.java` — `src/test/java/org/ups/electronicinvoice/infrastructure/EmitirFacturaFT.java`:
  `@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)` + `@AutoConfigureMockMvc`;
  nota: el contrato usa `type: string, format: number` unicamente para que openapi-generator mapee los campos monetarios a `java.math.BigDecimal` (evitando `Double`); Jackson serializa `BigDecimal` como un número JSON simple (ej. `96.6`, no `"96.60"` entre comillas) por defecto — el wire format sigue siendo JSON numérico. Sin pérdida de precisión: Jackson parsea el token numérico directo a `BigDecimal` sin pasar por `double`. Usar `jsonPath(...).value(96.60)` (comparación numérica) en las aserciones;
  - **AC1** (spec Escenario 1): `POST /api/v1/facturas` con `{clienteId:1, lineas:[{productoId:10,cantidad:2},{productoId:11,cantidad:1}]}` → HTTP 201, `lineas[0].descuentoAplicado=8.00`, `lineas[0].subtotal=84.00`, `lineas[1].descuentoAplicado=0.00`, `lineas[1].subtotal=30.00`, `baseImponible=114.00`, `iva=17.10`, `total=131.10`, `numero` matches `F-\d{4}-\d{6}`
  - **AC2** (spec Escenario 2): mismo request, verificar que `descuentoAplicado>0` para producto 10 sin campo extra en el request (descuento aplicado automáticamente)
  - **AC3**: `POST /api/v1/facturas` con `clienteId=9999` → HTTP 404
  - **AC4**: `POST /api/v1/facturas` con `lineas:[]` → HTTP 400
  - Tiempo de respuesta de AC1 < 2000 ms (SC-001 proxy)

> ✅ Verificar GREEN tras T034–T037 completos: `./gradlew test --tests "*.infrastructure.EmitirFacturaFT"` debe pasar.

**Checkpoint US-01**: `./gradlew test` — TODOS los tests pasan. US-01 independientemente funcional.

---

## Phase N: Polish & Cross-Cutting Concerns

**Purpose**: Verificar cobertura JaCoCo, validar quickstart, ejecutar build gate final.

- [X] T039 [P] Verify JaCoCo coverage — `./gradlew jacocoTestReport`; abrir `build/reports/jacoco/test/html/index.html`; verificar ≥ 80 % global y por clase en `domain/`, `application/usecase/`, `infrastructure/adapter/`; si hay gaps, añadir tests de cobertura; luego `./gradlew jacocoTestCoverageVerification` debe pasar
- [X] T040 [P] Run quickstart validation — con `./gradlew bootRun` en terminal separada, ejecutar los 4 escenarios curl de `specs/001-emision-factura-completa/quickstart.md` Sección 3; verificar respuestas esperadas y unicidad de número de factura (Sección 4)
- [X] T040b [P] Verify invoice number uniqueness under concurrency (SC-004) — write a test that invokes `generarNumeroFactura()` (or `POST /api/v1/facturas`) from ≥10 concurrent threads via `ExecutorService`, collects all returned `numero` values, and asserts no duplicates — `src/test/java/org/ups/electronicinvoice/infrastructure/adapter/out/jpa/FacturaJpaAdapterConcurrencyIT.java`
- [X] T041 Full build gate — `./gradlew clean test jacocoTestReport jacocoTestCoverageVerification`; build DEBE completar sin errores, sin warnings de cobertura, con todos los tests verdes

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: Sin dependencias — comenzar inmediatamente (T001–T005 en paralelo excepto T001 que puede bloquear T002)
- **Foundational (Phase 2)**: Depende de Phase 1 completa — **bloquea todo US-01**
- **US-01 (Phase 3)**: Seguir orden interno con checkpoints Red/Green
- **Polish (Phase N)**: Depende de Phase 3 completa

### Orden interno de Phase 3

```
T014, T015  →  verificar RED #1
    ↓
T016 → T017 → T018  (Green dominio)
    ↓
T019, T020, T021, T022 [paralelo]  →  T023 (use case)
    ↓
T024, T025, T026  →  verificar RED #2
    ↓
T027 → T028 → T029 → T030, T031 [paralelo] → T032  (Green JPA)
    ↓
T033  →  verificar RED #3
    ↓
T034 → T035 → T036 → T037  (Green REST)
    ↓
T038  →  verificar RED #4 → GREEN tras T034–T037
```

### Parallel Opportunities

```bash
# Phase 1 — Setup (todo en paralelo salvo T001 que debe ir primero):
T002, T003, T004, T005  # independientes entre sí

# Phase 2 — Foundational (en paralelo):
T007, T008, T009, T010, T011  # enums, exceptions, y modelos base

# Phase 3 — Ports (en paralelo tras domain Green):
T019, T020, T021, T022

# Phase 3 — JPA entities base (en paralelo):
T027, T029  # luego T028 depende de T027

# Phase 3 — JPA adapters (en paralelo tras T027+T029):
T030, T031  # luego T032 depende de T028

# Phase N — Polish (en paralelo):
T039, T040, T040b
```

---

## Implementation Strategy

### MVP — US-01 Completa

1. **Phase 1** (Setup): T001 → T002, T003, T004, T005
2. **Phase 2** (Foundational): T006 → T007–T011 paralelo → T012 → T013
3. **Red #1**: T014, T015 → verificar FALLO → Green: T016 → T017 → T018
4. **Ports**: T019–T022 paralelo → T023
5. **Red #2**: T024–T026 → verificar FALLO → Green JPA: T027–T032
6. **Red #3**: T033 → verificar FALLO → Green REST: T034–T037
7. **Red #4**: T038 → verificar FALLO → Green funcional (tras T034–T037 completos)
8. **Polish**: T039, T040, T040b paralelo → T041

### Notas

- `[P]` = archivos distintos sin dependencias incompletas — ejecutable en paralelo
- `[US1]` = trazabilidad directa a User Story 1 del spec.md
- Verificar SIEMPRE el Red phase antes de implementar — el test debe fallar
- Usar `@Sql({"/db/schema.sql", "/db/data.sql"})` en tests `@DataJpaTest` para inicializar BD correctamente
- JaCoCo excluye: `build/generated/**`, `**/*Entity.java`, `**/*Config.java`, `**/ElectronicInvoiceServiceApplication.java`
- El número de factura se genera en `FacturaJpaAdapter` usando `seq_numero_factura` de H2 — no en el dominio
- `EmitirFacturaService` recibe `tasaIva` como parámetro constructor para facilitar tests unitarios sin Spring context
