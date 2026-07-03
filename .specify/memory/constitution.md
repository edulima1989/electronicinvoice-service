<!--
SYNC IMPACT REPORT
==================
Version change: [TEMPLATE] → 1.0.0
Modified principles: N/A (initial ratification)
Added sections:
  - Core Principles (I through V)
  - Quality Standards & Metrics
  - Development Workflow
  - Governance
Removed sections: All template placeholder sections replaced
Templates requiring updates:
  - .specify/templates/plan-template.md ✅ — Constitution Check section aligned
  - .specify/templates/spec-template.md ✅ — BDD acceptance scenarios already present
  - .specify/templates/tasks-template.md ✅ — Test phases aligned with BDD principle
Follow-up TODOs:
  - None; all fields resolved from project context and user input.
-->

# Electronic Invoice Service Constitution

## Core Principles

### I. Clean Architecture (NON-NEGOTIABLE)

The system MUST be structured following Robert C. Martin's Clean Architecture. Layers are:
- **Domain**: Entities and business rules. No framework or infrastructure dependencies.
- **Application**: Use cases orchestrating domain logic. No direct framework coupling.
- **Infrastructure**: Adapters (REST controllers, JPA repositories, external services). Implements interfaces defined in inner layers.
- **Frameworks & Drivers**: Spring Boot wiring, Gradle build, H2/database config.

Dependency rule: source code dependencies MUST always point inward. Outer layers may depend on inner layers; inner layers MUST NOT depend on outer layers.

Every use case MUST be expressed as a single-responsibility class implementing a port (interface) defined in the Application layer.

### II. BDD Testing Strategy (NON-NEGOTIABLE)

All tests MUST be written using Behavior-Driven Development (BDD) with Given/When/Then semantics:
- **Unit tests**: Cover domain entities and use case logic in isolation. MUST use mocks/stubs for ports.
- **Integration tests**: Cover adapter implementations (JPA, REST) against real (in-memory) infrastructure.
- **Functional tests**: Cover end-to-end user scenarios via the REST API (Spring Boot test slice or full context).

Tests MUST be written **before** implementation (TDD/BDD Red-Green-Refactor cycle). A feature is not complete until all three test layers pass.

Use JUnit 5 with Mockito for unit tests; Spring Boot test slices (`@DataJpaTest`, `@WebMvcTest`) for integration; `@SpringBootTest` with `MockMvc` for functional tests.

### III. Clean Code & Design Principles (NON-NEGOTIABLE)

All production code MUST adhere to:
- **SOLID**: Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, Dependency Inversion — applied at every layer.
- **DRY** (Don't Repeat Yourself): Duplication of logic MUST be extracted; duplication of structure is acceptable when it prevents coupling.
- **YAGNI** (You Aren't Gonna Need It): No speculative code. Features are implemented only when a concrete requirement exists.

Code reviewers MUST reject any PR that violates these principles without documented justification in the Complexity Tracking table of the plan.

### IV. API First with OpenAPI (NON-NEGOTIABLE)

Every REST API MUST have an OpenAPI 3.x contract defined **before** implementation begins. The workflow is:
1. Author or update the OpenAPI contract in `src/main/resources/openapi/` (YAML format).
2. Generate server stubs and model DTOs using `openapi-generator` (Gradle plugin).
3. Implement the generated interfaces in the Infrastructure layer adapters.
4. The generated contract is the source of truth; hand-written controllers that bypass it are forbidden.

No endpoint may be deployed without a corresponding, versioned OpenAPI specification.

### V. Code Coverage Gates (NON-NEGOTIABLE)

Coverage is measured and enforced by **JaCoCo** on every build:
- **Per-class line coverage**: MUST be ≥ 80%.
- **Global line coverage**: MUST be ≥ 80%.

JaCoCo MUST be configured to **fail the build** if thresholds are not met. Coverage reports are generated at `build/reports/jacoco/`. Exclusions (e.g., generated DTO classes from openapi-generator, framework configuration classes) MUST be explicitly declared and reviewed during PR. Coverage exclusions for business logic are forbidden.

## Quality Standards & Metrics

### Build Quality Gates

Every pull request MUST pass all of the following before merging:
- All unit, integration, and functional tests green.
- JaCoCo coverage thresholds met (≥ 80% per class, ≥ 80% global).
- No unresolved compilation warnings related to unchecked operations or deprecated APIs.
- OpenAPI contract present and up-to-date for any changed or new endpoint.

### Dependency & Technology Standards

- **Language**: Java 26
- **Framework**: Spring Boot 4.x
- **Build tool**: Gradle (Groovy DSL)
- **ORM**: Spring Data JPA (H2 for development/test; production DB TBD)
- **Boilerplate reduction**: Lombok (strictly for `@Data`, `@Builder`, `@RequiredArgsConstructor` on DTOs and entities; not allowed in domain use case classes)
- **API generation**: openapi-generator Gradle plugin
- **Coverage**: JaCoCo Gradle plugin

### Clean Architecture Package Structure

```
org.ups.electronicinvoice
├── domain/
│   ├── model/          # Entities, value objects
│   └── exception/      # Domain exceptions
├── application/
│   ├── port/
│   │   ├── in/         # Use case interfaces (driving ports)
│   │   └── out/        # Repository/service interfaces (driven ports)
│   └── usecase/        # Use case implementations
├── infrastructure/
│   ├── adapter/
│   │   ├── in/rest/    # REST controllers (implement generated API interfaces)
│   │   └── out/jpa/    # JPA repository adapters
│   └── config/         # Spring configuration classes
```

## Development Workflow

### Feature Lifecycle

1. **Specify**: Create or update `specs/[###-feature-name]/spec.md` with BDD acceptance scenarios.
2. **Contract first**: Author OpenAPI YAML in `src/main/resources/openapi/`; run generator.
3. **Plan**: Create `specs/[###-feature-name]/plan.md` referencing Clean Architecture layers impacted.
4. **Test-first**: Write BDD tests (unit → integration → functional) matching acceptance scenarios. All MUST fail.
5. **Implement**: Write only the code needed to make tests pass. Follow SOLID/DRY/YAGNI.
6. **Verify coverage**: Run `./gradlew jacocoTestReport jacocoTestCoverageVerification`. Fix gaps.
7. **Review**: PR reviewed for Clean Architecture compliance, principle adherence, and OpenAPI alignment.

### Amendment Process

Any change to this constitution MUST:
1. Be proposed as a PR with a rationale document explaining the violation addressed or principle added.
2. Receive approval from at least one additional team member.
3. Increment the version following semantic versioning rules (see Governance).
4. Update all dependent templates and this Sync Impact Report header.

## Governance

This constitution supersedes all other coding conventions, framework defaults, and individual preferences within this project. When a conflict arises, the constitution takes precedence.

All pull requests MUST include a Constitution Check section (see `plan-template.md`) verifying compliance with all five principles. Non-compliance MUST be justified and tracked in the Complexity Tracking table.

Versioning policy:
- **MAJOR**: Removal or fundamental redefinition of a principle.
- **MINOR**: New principle, new mandatory section, or material expansion of guidance.
- **PATCH**: Clarifications, wording fixes, non-semantic refinements.

Compliance review is expected at the start of each feature cycle during the planning phase.

**Version**: 1.0.0 | **Ratified**: 2026-07-02 | **Last Amended**: 2026-07-02
