# Implementation Plan: Emisión de Factura Completa

**Branch**: `001-emision-factura-completa` | **Date**: 2026-07-02 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-emision-factura-completa/spec.md`

## Summary

El comerciante puede emitir una factura completa (cliente, líneas de producto con descuentos automáticos, IVA y total) en menos de 60 segundos mediante un endpoint REST `POST /api/v1/facturas`. La implementación sigue Clean Architecture con una capa de dominio pura, un único use case `EmitirFacturaService` y adaptadores JPA + REST generados desde un contrato OpenAPI 3.x.

## Technical Context

**Language/Version**: Java 26

**Primary Dependencies**: Spring Boot 4.1.0, Spring Data JPA, Spring Web MVC, Lombok, openapi-generator (Gradle plugin), JaCoCo (Gradle plugin), Mockito 5

**Storage**: H2 (in-memory, desarrollo y pruebas); producción TBD

**Testing**: JUnit 5, Mockito — unit; `@DataJpaTest`/`@WebMvcTest` — integration; `@SpringBootTest` + MockMvc — functional

**Target Platform**: Servidor Linux (JVM 26)

**Project Type**: web-service (REST API)

**Performance Goals**: Emisión de factura ≤ 60 s end-to-end (FR-007); tiempo de respuesta del endpoint `POST /api/v1/facturas` ≤ 2 s en condiciones normales de carga

**Constraints**: Precisión monetaria con `BigDecimal` (dos decimales, `HALF_UP`). Unicidad de número de factura garantizada bajo carga concurrente (constraint de BD + secuencia).

**Scale/Scope**: Historia única US-01; un usuario comerciante autenticado; catálogo de clientes y productos ya existente (fuera de alcance).

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Estado | Evidencia |
|-----------|--------|-----------|
| **I. Clean Architecture** | ✅ PASS | Capas domain/application/infrastructure separadas; dependencias apuntan hacia adentro; `EmitirFacturaService` no importa Spring ni JPA. |
| **II. BDD Testing** | ✅ PASS | Tests unitarios de dominio y use case (Mockito), integración con `@DataJpaTest`/`@WebMvcTest`, funcionales con `@SpringBootTest`. Se escriben antes que la implementación (Red-Green-Refactor). |
| **III. SOLID/DRY/YAGNI** | ✅ PASS | Un use case, una responsabilidad. Ports como interfaces (DIP/ISP). Sin código especulativo más allá de FR-001..FR-010. |
| **IV. API First / OpenAPI** | ✅ PASS | Contrato `invoice-api.yaml` definido antes de implementación; openapi-generator genera interfaz de controlador y DTOs. |
| **V. JaCoCo Coverage** | ✅ PASS | Plugin JaCoCo configurado en `build.gradle` con umbrales ≥ 80 % por clase y global; build falla si no se alcanzan. |

**Resultado**: Sin violaciones. No se requiere tabla de Complexity Tracking.

## Project Structure

### Documentation (this feature)

```text
specs/001-emision-factura-completa/
├── plan.md              # Este archivo
├── research.md          # Fase 0
├── data-model.md        # Fase 1
├── quickstart.md        # Fase 1
├── contracts/
│   └── invoice-api.yaml # Contrato OpenAPI 3.x (Fase 1)
└── tasks.md             # Fase 2 (/speckit-tasks)
```

### Source Code (repository root)

```text
src/
├── main/
│   ├── java/org/ups/electronicinvoice/
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Factura.java
│   │   │   │   ├── LineaFactura.java
│   │   │   │   ├── Cliente.java
│   │   │   │   ├── Producto.java
│   │   │   │   └── Descuento.java
│   │   │   └── exception/
│   │   │       ├── FacturaInvalidaException.java
│   │   │       ├── ClienteNoEncontradoException.java
│   │   │       └── ProductoNoEncontradoException.java
│   │   ├── application/
│   │   │   ├── port/
│   │   │   │   ├── in/
│   │   │   │   │   └── EmitirFacturaUseCase.java
│   │   │   │   └── out/
│   │   │   │       ├── BuscarClientePort.java
│   │   │   │       ├── BuscarProductoPort.java
│   │   │   │       └── GuardarFacturaPort.java
│   │   │   └── usecase/
│   │   │       └── EmitirFacturaService.java
│   │   └── infrastructure/
│   │       ├── adapter/
│   │       │   ├── in/rest/
│   │       │   │   └── FacturaRestAdapter.java
│   │       │   └── out/jpa/
│   │       │       ├── ClienteJpaAdapter.java
│   │       │       ├── ProductoJpaAdapter.java
│   │       │       ├── FacturaJpaAdapter.java
│   │       │       └── entity/
│   │       │           ├── FacturaEntity.java
│   │       │           ├── LineaFacturaEntity.java
│   │       │           ├── ClienteEntity.java
│   │       │           ├── ProductoEntity.java
│   │       │           └── DescuentoEntity.java
│   │       └── config/
│   │           └── ApplicationConfig.java
│   └── resources/
│       ├── db/
│       │   ├── schema.sql           # DDL: CREATE TABLE clientes, productos, descuentos,
│       │   │                        #       facturas, lineas_factura + secuencia numero_factura
│       │   └── data.sql             # DML: seed data (clientes, productos, descuentos de prueba)
│       ├── openapi/
│       │   └── invoice-api.yaml
│       └── application.properties   # spring.sql.init.schema-locations / data-locations → db/
└── test/
    └── java/org/ups/electronicinvoice/
        ├── domain/model/
        │   └── FacturaTest.java                   # unit – reglas de dominio
        ├── application/usecase/
        │   └── EmitirFacturaServiceTest.java       # unit – use case con ports mockeados
        └── infrastructure/adapter/
            ├── in/rest/
            │   └── FacturaRestAdapterIT.java       # integration – @WebMvcTest
            ├── out/jpa/
            │   ├── ClienteJpaAdapterIT.java        # integration – @DataJpaTest
            │   ├── ProductoJpaAdapterIT.java       # integration – @DataJpaTest
            │   └── FacturaJpaAdapterIT.java        # integration – @DataJpaTest
            └── EmitirFacturaFT.java                # functional – @SpringBootTest + MockMvc
```

**Structure Decision**: Single web-service project. Clean Architecture con tres capas Java bajo `org.ups.electronicinvoice`. El directorio `domain` no tiene dependencias de framework; `application` solo importa interfaces propias; `infrastructure` orquesta Spring Boot y JPA. Los DTOs de la API son generados por openapi-generator a `build/generated/`.
